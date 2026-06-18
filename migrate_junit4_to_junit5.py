#!/usr/bin/env python3
"""
Atomic JUnit 4 → JUnit 5 migration script.

Usage:
    python migrate_junit4_to_junit5.py [--dry-run] [--root <path>]
"""

import argparse
import difflib
import os
import re
import shutil
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple


# ---------------------------------------------------------------------------
# Transformation helpers
# ---------------------------------------------------------------------------

IMPORT_MAP: List[Tuple[str, Optional[str]]] = [
    # Removals first (order matters — more-specific before less-specific)
    (r'^import\s+org\.junit\.runner\.RunWith;\s*$', None),
    (r'^import\s+org\.mockito\.junit\.MockitoJUnitRunner;\s*$', None),
    (r'^import\s+org\.mockito\.junit\.MockitoRule;\s*$', None),
    (r'^import\s+org\.junit\.Rule;\s*$', None),
    # Replacements
    (r'^import\s+org\.junit\.Test;\s*$',
     'import org.junit.jupiter.api.Test;'),
    (r'^import\s+org\.junit\.Before;\s*$',
     'import org.junit.jupiter.api.BeforeEach;'),
    (r'^import\s+org\.junit\.After;\s*$',
     'import org.junit.jupiter.api.AfterEach;'),
    (r'^import\s+org\.junit\.BeforeClass;\s*$',
     'import org.junit.jupiter.api.BeforeAll;'),
    (r'^import\s+org\.junit\.AfterClass;\s*$',
     'import org.junit.jupiter.api.AfterAll;'),
    (r'^import\s+static\s+org\.junit\.Assert\.\*;\s*$',
     'import static org.junit.jupiter.api.Assertions.*;'),
    (r'^import\s+org\.junit\.Assert\.\*;\s*$',
     'import org.junit.jupiter.api.Assertions.*;'),
    (r'^import\s+org\.junit\.Assert;\s*$',
     'import org.junit.jupiter.api.Assertions;'),
]

ANNOTATION_MAP: List[Tuple[str, str]] = [
    # @RunWith(MockitoJUnitRunner.class) → @ExtendWith(MockitoExtension.class)
    (r'@RunWith\s*\(\s*MockitoJUnitRunner(?:\.class)?\s*\)',
     '@ExtendWith(MockitoExtension.class)'),
    # Generic @RunWith → @ExtendWith
    (r'@RunWith\s*\(', '@ExtendWith('),
    # Lifecycle annotations
    (r'(?<![\w.])@Before(?!\w|Each|All|Class)',  '@BeforeEach'),
    (r'(?<![\w.])@After(?!\w|Each|All|Class)',   '@AfterEach'),
    (r'(?<![\w.])@BeforeClass(?!\w)',             '@BeforeAll'),
    (r'(?<![\w.])@AfterClass(?!\w)',              '@AfterAll'),
]

# Assert.* → Assertions.*
ASSERT_CALL_RE = re.compile(r'\bAssert\.(\w+)\s*\(')

# @Rule public MockitoRule … — remove the whole field declaration line(s)
MOCKITO_RULE_FIELD_RE = re.compile(
    r'^\s*@Rule\b.*$\n(?:.*MockitoRule.*$\n)?', re.MULTILINE)

# Gradle dependency patterns
GRADLE_JUNIT4_DEP_RE = re.compile(
    r"^\s*testImplementation\s+['\"]junit:junit:[^'\"]+['\"]\s*$", re.MULTILINE)

JUPITER_API_LINE     = "    testImplementation 'org.junit.jupiter:junit-jupiter-api:5.10.2'"
JUPITER_ENGINE_LINE  = "    testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.10.2'"
MOCKITO_JUP_LINE     = "    testImplementation 'org.mockito:mockito-junit-jupiter:5.8.0'"
USE_JUNIT_PLATFORM   = "    test {\n        useJUnitPlatform()\n    }"


def _needs_extend_with(content: str) -> bool:
    return '@ExtendWith(MockitoExtension.class)' in content


def transform_java(original: str) -> Tuple[str, int]:
    """Return (transformed_content, replacement_count)."""
    content = original
    count = 0

    # --- Remove @Rule MockitoRule field declarations ---
    new_content, n = MOCKITO_RULE_FIELD_RE.subn('', content)
    if n:
        content = new_content
        count += n

    # --- Process line-by-line for imports ---
    lines = content.splitlines(keepends=True)
    new_lines: List[str] = []
    needs_extend_with_import = False
    needs_mockito_ext_import = False

    for line in lines:
        stripped = line.rstrip('\n').rstrip('\r')
        replaced = False
        for pattern, replacement in IMPORT_MAP:
            if re.match(pattern, stripped):
                if replacement is None:
                    # Remove the line entirely
                    count += 1
                    replaced = True
                    break
                else:
                    eol = line[len(stripped):]
                    new_lines.append(replacement + eol)
                    count += 1
                    replaced = True
                    break
        if not replaced:
            new_lines.append(line)

    content = ''.join(new_lines)

    # --- Annotation substitutions ---
    for pattern, replacement in ANNOTATION_MAP:
        new_content, n = re.subn(pattern, replacement, content)
        if n:
            content = new_content
            count += n

    # --- Assert.* → Assertions.* ---
    new_content, n = ASSERT_CALL_RE.subn(lambda m: f'Assertions.{m.group(1)}(', content)
    if n:
        content = new_content
        count += n

    # --- Inject missing imports for ExtendWith / MockitoExtension ---
    if _needs_extend_with(content):
        if 'import org.junit.jupiter.api.extension.ExtendWith;' not in content:
            needs_extend_with_import = True
        if 'import org.mockito.junit.jupiter.MockitoExtension;' not in content:
            needs_mockito_ext_import = True

    if needs_extend_with_import or needs_mockito_ext_import:
        # Insert after the last existing import line
        lines2 = content.splitlines(keepends=True)
        last_import_idx = -1
        for i, ln in enumerate(lines2):
            if re.match(r'^import\s+', ln):
                last_import_idx = i
        insert_at = last_import_idx + 1 if last_import_idx >= 0 else 0
        extras: List[str] = []
        if needs_extend_with_import:
            extras.append('import org.junit.jupiter.api.extension.ExtendWith;\n')
            count += 1
        if needs_mockito_ext_import:
            extras.append('import org.mockito.junit.jupiter.MockitoExtension;\n')
            count += 1
        lines2[insert_at:insert_at] = extras
        content = ''.join(lines2)

    return content, count


def transform_gradle(original: str) -> Tuple[str, int]:
    """Return (transformed_content, replacement_count)."""
    content = original
    count = 0

    # Replace JUnit 4 dep with Jupiter deps
    if GRADLE_JUNIT4_DEP_RE.search(content):
        replacement_block = '\n'.join([
            JUPITER_API_LINE,
            JUPITER_ENGINE_LINE,
            MOCKITO_JUP_LINE,
        ])
        content, n = GRADLE_JUNIT4_DEP_RE.subn(replacement_block, content)
        count += n

    # Ensure mockito-junit-jupiter is present even if junit4 dep was already gone
    if 'mockito-junit-jupiter' not in content:
        # Append after last testImplementation line
        lines = content.splitlines(keepends=True)
        last_test_impl = -1
        for i, ln in enumerate(lines):
            if 'testImplementation' in ln or 'testRuntimeOnly' in ln:
                last_test_impl = i
        if last_test_impl >= 0:
            lines.insert(last_test_impl + 1, MOCKITO_JUP_LINE + '\n')
            content = ''.join(lines)
            count += 1

    # Ensure useJUnitPlatform() block exists
    if 'useJUnitPlatform' not in content:
        content = content.rstrip() + '\n\n' + USE_JUNIT_PLATFORM + '\n'
        count += 1

    return content, count


# ---------------------------------------------------------------------------
# Validation
# ---------------------------------------------------------------------------

RESIDUAL_JUNIT4_IMPORT_RE = re.compile(
    r'^import\s+org\.junit\.(?!jupiter)(?!platform)(?!vintage)',
    re.MULTILINE,
)

REQUIRED_JUNIT5_IMPORT_RE = re.compile(
    r'^import\s+org\.junit\.jupiter\.',
    re.MULTILINE,
)

RESIDUAL_JUNIT4_ANNOTATION_RE = re.compile(
    r'(?<![\w.])@(?:Before|After|BeforeClass|AfterClass|RunWith|Rule)(?!\w|Each|All)',
)


def validate_java(path: str, content: str) -> List[str]:
    """Return list of validation error messages (empty = OK)."""
    errors: List[str] = []

    # Check for residual JUnit 4 imports
    for m in RESIDUAL_JUNIT4_IMPORT_RE.finditer(content):
        line_no = content[:m.start()].count('\n') + 1
        errors.append(f"{path}:{line_no}: residual JUnit 4 import: {m.group().strip()}")

    # Check for residual JUnit 4 annotations
    for m in RESIDUAL_JUNIT4_ANNOTATION_RE.finditer(content):
        line_no = content[:m.start()].count('\n') + 1
        errors.append(f"{path}:{line_no}: residual JUnit 4 annotation: {m.group().strip()}")

    # If the file has any @Test / @BeforeEach etc., it must have at least one JUnit 5 import
    has_test_annotations = bool(re.search(
        r'@(?:Test|BeforeEach|AfterEach|BeforeAll|AfterAll|ExtendWith)\b', content))
    if has_test_annotations and not REQUIRED_JUNIT5_IMPORT_RE.search(content):
        errors.append(f"{path}: has JUnit 5 annotations but no JUnit 5 imports found")

    return errors


def validate_gradle(path: str, content: str) -> List[str]:
    errors: List[str] = []
    if re.search(r"junit:junit:", content):
        errors.append(f"{path}: residual JUnit 4 dependency 'junit:junit' found")
    if 'junit-jupiter-api' not in content:
        errors.append(f"{path}: missing JUnit Jupiter API dependency")
    if 'useJUnitPlatform' not in content:
        errors.append(f"{path}: missing useJUnitPlatform() configuration")
    return errors


# ---------------------------------------------------------------------------
# File discovery
# ---------------------------------------------------------------------------

def find_java_test_files(root: Path) -> List[Path]:
    results: List[Path] = []
    for base in ['app/src/test', 'app/src/androidTest']:
        base_path = root / base
        if base_path.exists():
            for p in base_path.rglob('*.java'):
                results.append(p)
    return sorted(results)


def find_gradle_files(root: Path) -> List[Path]:
    results: List[Path] = []
    for candidate in ['app/build.gradle', 'build.gradle']:
        p = root / candidate
        if p.exists():
            results.append(p)
    return results


# ---------------------------------------------------------------------------
# Diff helper
# ---------------------------------------------------------------------------

def unified_diff(original: str, transformed: str, path: str) -> str:
    orig_lines = original.splitlines(keepends=True)
    new_lines  = transformed.splitlines(keepends=True)
    diff = difflib.unified_diff(
        orig_lines, new_lines,
        fromfile=f'a/{path}',
        tofile=f'b/{path}',
    )
    return ''.join(diff)


# ---------------------------------------------------------------------------
# Backup helper
# ---------------------------------------------------------------------------

def backup_file(root: Path, file_path: Path) -> None:
    backup_root = root / '.junit4-backup'
    rel = file_path.relative_to(root)
    dest = backup_root / rel
    dest.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(str(file_path), str(dest))


# ---------------------------------------------------------------------------
# Main orchestration
# ---------------------------------------------------------------------------

def main() -> int:
    parser = argparse.ArgumentParser(
        description='Atomically migrate JUnit 4 → JUnit 5 in an Android project.')
    parser.add_argument('--dry-run', action='store_true',
                        help='Print diffs without writing any files.')
    parser.add_argument('--root', default='.',
                        help='Project root directory (default: CWD).')
    args = parser.parse_args()

    root = Path(args.root).resolve()
    dry_run: bool = args.dry_run

    print(f"Project root : {root}")
    print(f"Mode         : {'DRY-RUN (no files written)' if dry_run else 'LIVE'}")
    print()

    # ------------------------------------------------------------------
    # Phase 1 — Collect & transform all files in memory
    # ------------------------------------------------------------------
    # pending: path → (original_content, transformed_content, replacement_count, file_type)
    pending: Dict[str, Tuple[str, str, int, str]] = {}

    java_files  = find_java_test_files(root)
    gradle_files = find_gradle_files(root)

    print(f"Found {len(java_files)} Java test file(s) and {len(gradle_files)} Gradle file(s).")
    print()

    for fp in java_files:
        original = fp.read_text(encoding='utf-8')
        transformed, count = transform_java(original)
        if transformed != original:
            pending[str(fp)] = (original, transformed, count, 'java')

    for fp in gradle_files:
        original = fp.read_text(encoding='utf-8')
        transformed, count = transform_gradle(original)
        if transformed != original:
            pending[str(fp)] = (original, transformed, count, 'gradle')

    if not pending:
        print("Nothing to migrate — all files appear to be already on JUnit 5.")
        return 0

    # ------------------------------------------------------------------
    # Phase 2 — Validation pass
    # ------------------------------------------------------------------
    print("Running validation pass...")
    all_errors: List[str] = []

    for path_str, (original, transformed, count, ftype) in pending.items():
        rel = os.path.relpath(path_str, str(root))
        if ftype == 'java':
            errs = validate_java(rel, transformed)
        else:
            errs = validate_gradle(rel, transformed)
        all_errors.extend(errs)

    if all_errors:
        print("\n[VALIDATION FAILED] The following issues were found in transformed content:")
        for err in all_errors:
            print(f"  ERROR: {err}")
        print("\nNo files were written. Fix the migration script and retry.")
        return 1

    print("Validation passed.\n")

    # ------------------------------------------------------------------
    # Phase 3 — Dry-run: print diffs
    # ------------------------------------------------------------------
    if dry_run:
        for path_str, (original, transformed, count, ftype) in sorted(pending.items()):
            rel = os.path.relpath(path_str, str(root))
            diff = unified_diff(original, transformed, rel)
            if diff:
                print(diff)
        # Fall through to summary
    else:
        # ------------------------------------------------------------------
        # Phase 4 — Atomic write: backup then write all files
        # ------------------------------------------------------------------
        print("Backing up originals to .junit4-backup/ ...")
        for path_str in pending:
            backup_file(root, Path(path_str))

        print("Writing transformed files...")
        for path_str, (original, transformed, count, ftype) in pending.items():
            Path(path_str).write_text(transformed, encoding='utf-8')
            rel = os.path.relpath(path_str, str(root))
            print(f"  Written: {rel}  ({count} replacement(s))")

    # ------------------------------------------------------------------
    # Phase 5 — Summary report
    # ------------------------------------------------------------------
    print()
    print("=" * 60)
    print("MIGRATION SUMMARY")
    print("=" * 60)
    total_replacements = 0
    for path_str, (original, transformed, count, ftype) in sorted(pending.items()):
        rel = os.path.relpath(path_str, str(root))
        print(f"  {rel:60s}  {count:4d} replacement(s)")
        total_replacements += count
    print("-" * 60)
    print(f"  Files changed : {len(pending)}")
    print(f"  Total replacements : {total_replacements}")
    if dry_run:
        print("  (DRY-RUN — no files were written)")
    print("=" * 60)

    return 0


if __name__ == '__main__':
    sys.exit(main())
