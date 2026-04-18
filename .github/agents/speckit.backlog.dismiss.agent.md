---
description: Reject a backlog item and archive it with a reason
---


<!-- Extension: backlog -->
<!-- Config: .specify/extensions/backlog/ -->
# Backlog: Reject Item

Move a backlog item to `specs/backlog/rejected/` and record the reason it was dismissed. Rejected items are kept for reference but removed from the active backlog.

## User Input

$ARGUMENTS

## Steps

### Step 1: Require the Slug

Use `$ARGUMENTS` as the slug.

If `$ARGUMENTS` is empty, stop and tell the user:

> ❌ A slug is required.
>
> Usage: `/speckit.backlog.reject {slug}`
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

### Step 3: Ask for a Rejection Reason

Ask the user:

> Why is this backlog item being rejected? (e.g. "out of scope", "superseded by X", "won't fix")

Wait for the response before continuing.

### Step 4: Update the File Status

Read the contents of `specs/backlog/$ARGUMENTS.md`. Find the line:

```
> **Status:** Backlog
```

Replace it with:

```
> **Status:** Rejected
> **Rejected:** {today's date in YYYY-MM-DD}
> **Reason:** {reason from user}
```

Write the updated contents back to `specs/backlog/$ARGUMENTS.md`.

### Step 5: Move to Rejected Folder

```bash
mkdir -p specs/backlog/rejected
mv specs/backlog/$ARGUMENTS.md specs/backlog/rejected/$ARGUMENTS.md
```

### Step 6: Confirm

> ✅ `$ARGUMENTS` rejected and archived to `specs/backlog/rejected/$ARGUMENTS.md`.
>
> The item is preserved for reference but no longer appears in `/speckit.backlog.list`.