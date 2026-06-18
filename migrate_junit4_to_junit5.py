#!/usr/bin/env python3
"""
JUnit 4 -> JUnit 5 Migration Script

Atomically migrates all JUnit 4 test files and Gradle build files to JUnit 5
in an Android project.

Usage:
    python3 migrate_junit4_to_junit5.py [--dry-run] [--root <path>]
"""

import argparse
import os
import re
import shutil
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple


# ---------------------------------------------------------------------------
# Constants
# ---------------------------------------------------------------------------

BACKUP_DIR_NAME = ".junit4-backup"

# Import substitutions: (old_pattern, new_string)
# Order matters — more specific patterns first
IMPORT_SUBSTITUTIONS: List[Tuple[str, Optional[str]]] = [
    # Static assert import
    (r"import static org\.junit\.Assert\.\*;",
     "import static org.junit.jupiter.api.Assertions.*;"),
    # Individual assert static imports
    (r"import static org\.junit\.Assert\.([a-zA-Z]+);",
     r"import static org.junit.jupiter.api.Assertions.\1;"),
    # Core lifecycle imports
    (r"import org\.junit\.Test;",
     "import org.junit.jupiter.api.Test;"),
    (r"import org\.junit\.Before;",
     "import org.junit.jupiter.api.BeforeEach;"),
    (r"import org\.junit\.After;",
     "import org.junit.jupiter.api.AfterEach;"),
    (r"import org\.junit\.BeforeClass;",
     "import org.junit.jupiter.api.BeforeAll;"),
    (r"import org\.junit\.AfterClass;",
     "import org.junit.jupiter.api.AfterAll;"),
    # Assert class import
    (r"import org\.junit\.Assert\.\*;",
     "import org.junit.jupiter.api.Assertions.*;"),
    (r"import org\.junit\.Assert;",
     "import org.junit.jupiter.api.Assertions;"),
    # Runner/Rule imports — remove (return None means delete line)
    (r"import org\.junit\.runner\.RunWith;", None),
    (r"import org\.mockito\.junit\.MockitoJUnitRunner;", None),
    (r"import org\.mockito\.junit\.MockitoRule;", None),
    (r"import org\.junit\.Rule;", None),
    # Catch-all for any remaining org.junit (non-jupiter) imports — flag but keep
]

# Annotation substitutions applied line-by-line
ANNOTATION_SUBSTITUTIONS: List[Tuple[str, Optional[str]]] = [
    # @RunWith(MockitoJUnitRunner.class) -> @ExtendWith(MockitoExtension.class)
    (r"@RunWith\(MockitoJUnitRunner(?:\.Silent)?\.class\)",
     "@ExtendWith(MockitoExtension.class)"),
    # Generic @RunWith -> @ExtendWith (best-effort)
    (r"@RunWith\(([^)]+)\.class\)",
     r"@ExtendWith(\1.class)"),
    # Lifecycle annotations
    (r"@Before\b", "@BeforeEach"),
    (r"@After\b", "@AfterEach"),
    (r"@BeforeClass\b", "@BeforeAll"),
    (r"@AfterClass\b", "@AfterAll"),
]

# Assert method call substitutions
ASSERT_CALL_SUBSTITUTIONS: List[Tuple[str, str]] = [
    (r"\bAssert\.assertEquals\(", "Assertions.assertEquals("),
    (r"\bAssert\.assertNotEquals\(", "Assertions.assertNotEquals("),
    (r"\bAssert\.assertTrue\(", "Assertions.assertTrue("),
    (r"\bAssert\.assertFalse\(", "Assertions.assertFalse("),
    (r"\bAssert\.assertNull\(", "Assertions.assertNull("),
    (r"\bAssert\.assertNotNull\(", "Assertions.assertNotNull("),
    (r"\bAssert\.assertSame\(", "Assertions.assertSame("),
    (r"\bAssert\.assertNotSame\(", "Assertions.assertNotSame("),
    (r"\bAssert\.assertArrayEquals\(", "Assertions.assertArrayEquals("),
    (r"\bAssert\.assertThat\(", "Assertions.assertThat("),
    (r"\bAssert\.fail\(", "Assertions.fail("),
]

# Gradle dependency substitutions
JUNIT4_DEP_PATTERN = r"\s*testImplementation\s+['\"]junit:junit:[^'\"]+['\"]\s*"
JUNIT5_DEPS = (
    "    testImplementation 'org.junit.jupiter:junit-jupiter-api:5.10.2'\n"
    "    testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.10.2'\n"
    "    testImplementation 'org.mockito:mockito-junit-jupiter:5.8.0'\n"
)
MOCKITO_JUPITER_DEP = "testImplementation 'org.mockito:mockito-junit-jupiter:5.8.0'"
USE_JUNIT_PLATFORM_BLOCK = "\n    test {\n        useJUnitPlatform()\n    }\n"


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Migrate JUnit 4 test files and Gradle configs to JUnit 5."
    )
    parser.add_argument(
        "--dry-run",
        action="store_true",
        default=False,
        help="Print diffs without writing any files.",
    )
    parser.add_argument(
        "--root",
        type=str,
        default=None,
        help="Repository root directory (defaults to current working directory).",
    )
    return parser.parse_args()


# ---------------------------------------------------------------------------
# Filesystem walking
# ---------------------------------------------------------------------------

def find_java_test_files(root: Path) -> List[Path]:
    """Walk the repo and return all .java files under test source sets."""
    test_dirs = [
        root / "app" / "src" / "test",
        root / "app" / "src" / "androidTest",
    ]
    java_files: List[Path] = []
    for test_dir in test_dirs:
        if test_dir.exists():
            for java_file in test_dir.rglob("*.java"):
                java_files.append(java_file)
        else:
            print(f"  [INFO] Test directory not found, skipping: {test_dir}")
    # Also walk any other module test directories (multi-module projects)
    for path in root.rglob("*.java"):
        if path in java_files:
            continue
        parts = path.parts
        if "src" in parts:
            src_idx = len(parts) - 1 - parts[::-1].index("src")
            if src_idx + 1 < len(parts) and parts[src_idx + 1] in ("test", "androidTest"):
                java_files.append(path)
    return sorted(set(java_files))


def find_gradle_files(root: Path) -> List[Path]:
    """Return relevant .gradle files (root build.gradle and app/build.gradle)."""
    candidates = [
        root / "build.gradle",
        root / "app" / "build.gradle",
    ]
    # Also discover any other module build.gradle files
    for gradle_file in root.rglob("build.gradle"):
        if gradle_file not in candidates:
            candidates.append(gradle_file)
    return [f for f in candidates if f.exists()]


# ---------------------------------------------------------------------------
# Backup mechanism
# ---------------------------------------------------------------------------

def backup_file(file_path: Path, root: Path, dry_run: bool) -> Optional[Path]:
    """
    Copy the original file to .junit4-backup/ preserving relative path.
    Returns the backup path, or None if dry_run.
    """
    backup_root = root / BACKUP_DIR_NAME
    try:
        relative = file_path.relative_to(root)
    except ValueError:
        relative = Path(file_path.name)
    backup_path = backup_root / relative

    if dry_run:
        print(f"  [DRY-RUN] Would backup: {relative} -> {BACKUP_DIR_NAME}/{relative}")
        return None

    backup_path.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(str(file_path), str(backup_path))
    print(f"  [BACKUP]  {relative} -> {BACKUP_DIR_NAME}/{relative}")
    return backup_path


def backup_all_files(
    files: List[Path],
    root: Path,
    dry_run: bool,
) -> Dict[Path, Optional[Path]]:
    """
    Backup all target files before any writes occur.
    Returns mapping of original path -> backup path.
    """
    print("\n=== Backing up original files ===")
    backup_map: Dict[Path, Optional[Path]] = {}
    for f in files:
        backup_map[f] = backup_file(f, root, dry_run)
    return backup_map


# ---------------------------------------------------------------------------
# Java source transformation
# ---------------------------------------------------------------------------

def needs_extend_with_mockito(content: str) -> bool:
    """Check if the file will end up with @ExtendWith(MockitoExtension.class)."""
    return bool(
        re.search(r"@RunWith\(MockitoJUnitRunner(?:\.Silent)?\.class\)", content)
        or re.search(r"@ExtendWith\(MockitoExtension\.class\)", content)
    )


def already_migrated(content: str) -> bool:
    """Return True if the file appears to already use JUnit 5 imports."""
    return (
        "import org.junit.jupiter" in content
        and "import org.junit.Test;" not in content
        and "import org.junit.Before;" not in content
        and "import org.junit.runner.RunWith;" not in content
    )


def transform_java_content(content: str) -> Tuple[str, int]:
    """
    Apply all JUnit 4 -> JUnit 5 transformations to Java source content.
    Returns (new_content, change_count).
    """
    if already_migrated(content):
        return content, 0

    lines = content.splitlines(keepends=True)
    new_lines: List[str] = []
    change_count = 0
    needs_extend_with = needs_extend_with_mockito(content)
    added_extend_with_import = False
    added_mockito_ext_import = False
    has_extend_with_import = "import org.junit.jupiter.api.extension.ExtendWith;" in content
    has_mockito_ext_import = "import org.mockito.junit.jupiter.MockitoExtension;" in content

    # Track @Rule MockitoRule field removal (multi-line aware via state machine)
    skip_mockito_rule_field = False
    brace_depth_at_rule = 0

    for line in lines:
        original_line = line
        transformed = line
        drop_line = False

        # --- Handle @Rule MockitoRule field removal ---
        if skip_mockito_rule_field:
            # Skip until end of field declaration (semicolon at top level)
            if ";" in transformed:
                skip_mockito_rule_field = False
                change_count += 1
            continue

        # Detect @Rule public MockitoRule ... field
        if re.search(r"@Rule", transformed) and re.search(r"MockitoRule", transformed):
            # Single-line field declaration
            if ";" in transformed:
                change_count += 1
                continue  # drop this line
            else:
                skip_mockito_rule_field = True
                change_count += 1
                continue

        # --- Import substitutions ---
        for pattern, replacement in IMPORT_SUBSTITUTIONS:
            if re.search(pattern, transformed):
                if replacement is None:
                    drop_line = True
                    change_count += 1
                    break
                else:
                    new_transformed = re.sub(pattern, replacement, transformed)
                    if new_transformed != transformed:
                        transformed = new_transformed
                        change_count += 1
                break  # only first matching import rule applies per line

        if drop_line:
            # Inject ExtendWith/MockitoExtension imports after last removed runner import
            if needs_extend_with and not added_extend_with_import and not has_extend_with_import:
                new_lines.append("import org.junit.jupiter.api.extension.ExtendWith;\n")
                added_extend_with_import = True
                change_count += 1
            if needs_extend_with and not added_mockito_ext_import and not has_mockito_ext_import:
                new_lines.append("import org.mockito.junit.jupiter.MockitoExtension;\n")
                added_mockito_ext_import = True
                change_count += 1
            continue

        # --- Annotation substitutions ---
        for pattern, replacement in ANNOTATION_SUBSTITUTIONS:
            if re.search(pattern, transformed):
                if replacement is None:
                    drop_line = True
                    change_count += 1
                    break
                else:
                    new_transformed = re.sub(pattern, replacement, transformed)
                    if new_transformed != transformed:
                        transformed = new_transformed
                        change_count += 1

        if drop_line:
            continue

        # --- Assert call substitutions ---
        for pattern, replacement in ASSERT_CALL_SUBSTITUTIONS:
            new_transformed = re.sub(pattern, replacement, transformed)
            if new_transformed != transformed:
                transformed = new_transformed
                change_count += 1

        new_lines.append(transformed)

    new_content = "".join(new_lines)

    # Ensure ExtendWith/MockitoExtension imports exist if needed and not yet added
    if needs_extend_with:
        if not has_extend_with_import and not added_extend_with_import:
            # Insert after last jupiter import or before class declaration
            new_content = _inject_import(
                new_content,
                "import org.junit.jupiter.api.extension.ExtendWith;",
            )
            change_count += 1
        if not has_mockito_ext_import and not added_mockito_ext_import:
            new_content = _inject_import(
                new_content,
                "import org.mockito.junit.jupiter.MockitoExtension;",
            )
            change_count += 1

    return new_content, change_count


def _inject_import(content: str, import_stmt: str) -> str:
    """Inject an import statement after the last existing import line."""
    lines = content.splitlines(keepends=True)
    last_import_idx = -1
    for i, line in enumerate(lines):
        if line.strip().startswith("import "):
            last_import_idx = i
    if last_import_idx >= 0:
        lines.insert(last_import_idx + 1, import_stmt + "\n")
    else:
        # Fallback: insert after package declaration
        for i, line in enumerate(lines):
            if line.strip().startswith("package "):
                lines.insert(i + 1, "\n" + import_stmt + "\n")
                break
        else:
            lines.insert(0, import_stmt + "\n")
    return "".join(lines)


# ---------------------------------------------------------------------------
# Gradle transformation
# ---------------------------------------------------------------------------

def gradle_already_migrated(content: str) -> bool:
    """Return True if the gradle file already has JUnit 5 deps."""
    return "junit-jupiter-api" in content


def transform_gradle_content(content: str) -> Tuple[str, int]:
    """
    Apply JUnit 4 -> JUnit 5 dependency substitutions to a Gradle build file.
    Returns (new_content, change_count).
    """
    if gradle_already_migrated(content):
        return content, 0

    change_count = 0
    new_content = content

    # Replace JUnit 4 dep line with JUnit 5 deps
    junit4_pattern = re.compile(
        r"[ \t]*testImplementation\s+['\"]junit:junit:[^'\"]+['\"][ \t]*\n?"
    )
    if junit4_pattern.search(new_content):
        new_content = junit4_pattern.sub(JUNIT5_DEPS, new_content, count=1)
        change_count += 1
    else:
        # JUnit 4 dep not found — check if we need to add JUnit 5 deps
        if "junit-jupiter" not in new_content and "dependencies" in new_content:
            # Inject into dependencies block
            new_content = re.sub(
                r"(dependencies\s*\{)",
                r"\1\n" + JUNIT5_DEPS,
                new_content,
                count=1,
            )
            change_count += 1

    # Add mockito-junit-jupiter if not present
    if MOCKITO_JUPITER_DEP not in new_content and "mockito-core" in new_content:
        # Insert after mockito-core line
        new_content = re.sub(
            r"([ \t]*(?:testImplementation|androidTestImplementation)\s+['\"]org\.mockito:mockito-core:[^'\"]+['\"][ \t]*\n)",
            r"\1    " + MOCKITO_JUPITER_DEP + "\n",
            new_content,
            count=1,
        )
        change_count += 1

    # Ensure test { useJUnitPlatform() } block exists
    if "useJUnitPlatform" not in new_content and "android {" in new_content:
        # Append before the last closing brace of android block — simpler: append at end
        new_content = new_content.rstrip() + "\n" + USE_JUNIT_PLATFORM_BLOCK
        change_count += 1

    return new_content, change_count


# ---------------------------------------------------------------------------
# Diff utility
# ---------------------------------------------------------------------------

def print_diff(original: str, modified: str, file_path: Path) -> None:
    """Print a simple unified-style diff between original and modified content."""
    import difflib
    original_lines = original.splitlines(keepends=True)
    modified_lines = modified.splitlines(keepends=True)
    diff = difflib.unified_diff(
        original_lines,
        modified_lines,
        fromfile=f"a/{file_path}",
        tofile=f"b/{file_path}",
        lineterm="",
    )
    diff_text = "".join(diff)
    if diff_text:
        print(diff_text)
    else:
        print("  (no changes)")


# ---------------------------------------------------------------------------
# Main orchestration
# ---------------------------------------------------------------------------

def main() -> int:
    args = parse_args()
    dry_run: bool = args.dry_run
    root = Path(args.root).resolve() if args.root else Path.cwd()

    print(f"JUnit 4 -> JUnit 5 Migration")
    print(f"  Root:    {root}")
    print(f"  Dry-run: {dry_run}")
    print()

    # --- Discover files ---
    print("=== Discovering files ===")
    java_files = find_java_test_files(root)
    gradle_files = find_gradle_files(root)

    print(f"  Found {len(java_files)} Java test file(s):")
    for f in java_files:
        print(f"    {f.relative_to(root)}")
    print(f"  Found {len(gradle_files)} Gradle file(s):")
    for f in gradle_files:
        print(f"    {f.relative_to(root)}")
    print()

    all_target_files = java_files + gradle_files

    if not all_target_files:
        print("No target files found. Nothing to do.")
        return 0

    # --- Collect all transformations in memory (atomic) ---
    print("=== Computing transformations ===")
    pending_writes: Dict[Path, str] = {}  # path -> new content
    skipped_files: List[Path] = []
    total_changes = 0

    for file_path in java_files:
        try:
            original = file_path.read_text(encoding="utf-8")
        except OSError as e:
            print(f"  [ERROR] Cannot read {file_path}: {e}")
            continue

        new_content, changes = transform_java_content(original)
        if changes == 0:
            skipped_files.append(file_path)
            print(f"  [SKIP]   {file_path.relative_to(root)} (already migrated or no changes)")
        else:
            pending_writes[file_path] = new_content
            total_changes += changes
            print(f"  [CHANGE] {file_path.relative_to(root)} ({changes} substitution(s))")
            if dry_run:
                print_diff(original, new_content, file_path.relative_to(root))

    for file_path in gradle_files:
        try:
            original = file_path.read_text(encoding="utf-8")
        except OSError as e:
            print(f"  [ERROR] Cannot read {file_path}: {e}")
            continue

        new_content, changes = transform_gradle_content(original)
        if changes == 0:
            skipped_files.append(file_path)
            print(f"  [SKIP]   {file_path.relative_to(root)} (already migrated or no changes)")
        else:
            pending_writes[file_path] = new_content
            total_changes += changes
            print(f"  [CHANGE] {file_path.relative_to(root)} ({changes} substitution(s))")
            if dry_run:
                print_diff(original, new_content, file_path.relative_to(root))

    print()

    if not pending_writes:
        print("=== No changes needed. Project may already be migrated. ===")
        return 0

    if dry_run:
        print(f"=== DRY-RUN complete: {len(pending_writes)} file(s) would be modified ===")
        print(f"    Total substitutions: {total_changes}")
        return 0

    # --- Backup originals BEFORE any writes ---
    backup_all_files(list(pending_writes.keys()), root, dry_run=False)
    print()

    # --- Atomic write phase ---
    print("=== Writing migrated files ===")
    written = 0
    errors = 0
    for file_path, new_content in pending_writes.items():
        try:
            file_path.write_text(new_content, encoding="utf-8")
            print(f"  [WRITE]  {file_path.relative_to(root)}")
            written += 1
        except OSError as e:
            print(f"  [ERROR]  Failed to write {file_path}: {e}")
            errors += 1

    print()
    print("=== Migration Summary ===")
    print(f"  Files changed:  {written}")
    print(f"  Files skipped:  {len(skipped_files)}")
    print(f"  Total changes:  {total_changes}")
    print(f"  Errors:         {errors}")
    print(f"  Backups in:     {root / BACKUP_DIR_NAME}")

    if errors > 0:
        print("\n[WARNING] Some files could not be written. Check errors above.")
        return 1

    print("\n[SUCCESS] Migration complete.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
