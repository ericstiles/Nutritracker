# Quickstart: Backlog Promote

## What this feature delivers

1. **`speckit.promote` command** — promote a backlog item to a full feature spec in one command
2. **Numbering fix** — `create-new-feature.sh` now counts `_backlog/` items when auto-assigning the next branch number

## Using the promote command

```
/speckit.promote 023-add-food-ux-fixes
```

Or by number prefix only:

```
/speckit.promote 023
```

Claude will:
1. Find `specs/_backlog/023-add-food-ux-fixes/spec.md`
2. Create a new numbered feature branch (e.g. `024-add-food-ux-fixes`)
3. Expand the backlog content into a full spec (same as running `/speckit.specify` with the backlog text as input)
4. Leave you on the new branch, ready for `/speckit.plan`

## Files changed

| File | Change |
|------|--------|
| `.claude/commands/speckit.promote.md` | New command (created) |
| `.specify/scripts/bash/create-new-feature.sh` | Fix `get_highest_from_specs()` to scan `_backlog/` |

## Verify the numbering fix

```bash
# Should assign 024 (highest backlog item is 023)
.specify/scripts/bash/create-new-feature.sh "test feature" --json --short-name "test"
```
