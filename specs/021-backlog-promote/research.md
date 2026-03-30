# Research: Backlog Promote

## How speckit commands work

**Decision**: Commands are `.md` files in `.claude/commands/` with YAML frontmatter + a Markdown body of instructions for Claude.

**Key findings from reading `speckit.specify.md`**:
- Frontmatter has `description` and optional `handoffs` (buttons Claude presents after completion)
- The body is a plain-language prompt Claude executes when the command is invoked
- `$ARGUMENTS` is the text the user typed after the command name
- Commands can reference shell scripts (e.g., `create-new-feature.sh`) via Bash tool

**Rationale**: The promote command will follow the same format — YAML frontmatter + step-by-step Markdown instructions.

---

## How backlog scanning should work in create-new-feature.sh

**Decision**: Extend `get_highest_from_specs()` to also iterate over `$SPECS_DIR/_backlog/*`.

**Current behaviour**: The function scans `$SPECS_DIR/*` (one level deep). The `_backlog/` directory itself gets found but its numeric prefix (none — starts with `_`) is ignored. Items inside `_backlog/` are never visited.

**Fix**: Add a second scan loop over `$SPECS_DIR/_backlog/` so backlog numbers are included in the max calculation. No other part of the script needs to change.

**Rationale**: Minimal diff, no behavioural change except the highest-number calculation now includes backlog items.

---

## How speckit.promote should delegate to speckit.specify

**Decision**: The promote command inlines the speckit.specify workflow rather than calling speckit.specify as a sub-command. It loads the backlog spec content and uses it as the pre-seeded `$ARGUMENTS` value.

**Rationale**: Claude Code commands cannot programmatically invoke other commands. The promote command must either inline the logic or instruct Claude to follow the specify process manually. Inlining avoids duplication of the branch-creation step (which would otherwise run twice).

**Approach**: Promote command will:
1. Resolve the backlog item path from the user's argument
2. Read the backlog spec
3. Run `create-new-feature.sh` once to create the branch and copy the template
4. Execute the specify expansion process (same logic as speckit.specify) with the backlog content as input — without re-running the branch creation step

---

## Alternatives considered

| Option | Rejected because |
|--------|-----------------|
| Call `/speckit.specify` as a sub-command | Claude Code has no mechanism to invoke commands programmatically |
| Copy verbatim (Option A) | Backlog specs are informal; would produce incomplete specs that fail checklist validation |
| Separate promote script + calling speckit.specify manually | Two-step UX worse than one command; user still has to run specify after promote |
