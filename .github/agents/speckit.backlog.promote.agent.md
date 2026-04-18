---
description: Promote a backlog item to an active spec using speckit.specify
handoffs:
- label: Clarify the spec
  agent: speckit.clarify
- label: Generate a plan
  agent: speckit.plan
---


<!-- Extension: backlog -->
<!-- Config: .specify/extensions/backlog/ -->
# Backlog: Promote Item

Promote a backlog item from `specs/backlog/` into the full spec workflow by passing it to `speckit.specify`.

## User Input

$ARGUMENTS

## Steps

### Step 1: Require the Slug

The slug is required. Use `$ARGUMENTS` as the slug.

If `$ARGUMENTS` is empty, stop and tell the user:

> ❌ A slug is required.
>
> Usage: `/speckit.backlog.promote {slug}`
>
> Run `/speckit.backlog.list` to see available backlog items.

### Step 2: Verify the Backlog File Exists

```bash
ls specs/backlog/$ARGUMENTS.md
```

If the file does not exist, stop and inform the user:

> ❌ No backlog item found at `specs/backlog/$ARGUMENTS.md`.
>
> Run `/speckit.backlog.list` to see available items.

### Step 3: Read the Backlog File

Read the full contents of `specs/backlog/$ARGUMENTS.md`. This will be used as the feature description input to `speckit.specify`.

### Step 4: Execute speckit-specify Inline

Do NOT use the Skill tool to invoke `speckit-specify` — it has `disable-model-invocation: true` and will error.

Instead:
1. Read `.claude/skills/speckit-specify/SKILL.md` to load the full speckit-specify instructions
2. Execute those instructions directly, using the contents of the backlog file as the `$ARGUMENTS` / feature description input

This will:
- Create a new feature branch
- Generate a full spec file from the backlog item's content
- Run the spec quality validation checklist

### Step 5: Remove the Backlog Item

After `speckit.specify` completes successfully, remove the backlog file:

```bash
rm specs/backlog/$ARGUMENTS.md
```

Then check if the backlog directory is now empty:

```bash
ls specs/backlog/
```

If empty, ask the user:

> The backlog is now empty. Remove the `specs/backlog/` directory? (y/N)

If yes:

```bash
rmdir specs/backlog/
```

### Step 6: Confirm

> ✅ Promoted `$ARGUMENTS` from backlog — spec workflow started via `speckit.specify`.