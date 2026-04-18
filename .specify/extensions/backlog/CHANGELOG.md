# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

---

## [1.1.1] - 2026-04-09

### Added
- `after_tasks` hook to prompt adding newly discovered scope items to the backlog
- `backlog.edit {slug}` — AI-assisted editing of an existing backlog item
- `backlog.show {slug}` — display a single item's full content
- `backlog.list --rejected` — show archived items with rejection reasons
- `changelog-update` skill for managing CHANGELOG.md entries and releases

### Changed
- Replaced `v`-prefixed git tags with unprefixed semver tags; updated pre-push hook and release workflow to match

### Fixed
- `update-install.sh` auto-confirm to skip the `Continue? [y/N]` prompt

### Documentation
- Update README with `reject` command, priority field, and actual `promote` behavior

---

## [1.0.0] - 2026-04-08

### Added
- `speckit.backlog.reject` command to archive dismissed backlog items with a reason
- `speckit.backlog.promote` now invokes `speckit.specify` with backlog content instead of moving the file
- `speckit.backlog.promote` handoffs to `speckit.clarify` and `speckit.plan` after promoting
- Priority field on backlog items (`high` / `medium` / `low`) with priority-first sorting in list output
- Created date as second column in list table output
- Markdown table rendering for list output (replaces raw script output)
- Deterministic bash script for list command
- `update-install.sh` helper for reinstalling across multiple projects
- Prompt for description after title in `add` command
- `.extensionignore` to prevent recursive copy when installing from repo root
- `speckit.specify` declared as required command dependency in `extension.yml`
- MIT LICENSE file

### Fixed
- Sort low priority last; treat empty priority as medium; anchor priority grep
- Execute `speckit-specify` inline instead of invoking via Skill tool
- Use `specs/` folder instead of `spec/`
- Updated `extension.yml` descriptions to reflect `speckit.specify` workflow

---

## [0.1.0] - 2026-04-03

### Added
- Initial extension with `speckit.backlog.add`, `speckit.backlog.list`, and `speckit.backlog.promote` commands
- Backlog items stored in `specs/backlog/` as Markdown files

[Unreleased]: https://github.com/spec-kit/spec-kit-backlog/compare/1.1.1...HEAD
[1.1.1]: https://github.com/spec-kit/spec-kit-backlog/compare/1.0.0...1.1.1
[1.0.0]: https://github.com/spec-kit/spec-kit-backlog/compare/0.1.0...1.0.0
[0.1.0]: https://github.com/spec-kit/spec-kit-backlog/releases/tag/0.1.0
