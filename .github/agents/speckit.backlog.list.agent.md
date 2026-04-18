---
description: List all items currently in the spec backlog
---


<!-- Extension: backlog -->
<!-- Config: .specify/extensions/backlog/ -->
# Backlog: List Items

Show all spec items currently waiting in `specs/backlog/`, sorted by creation date (oldest first).

## Steps

### Step 1: Run the list script

```bash
bash .specify/extensions/backlog/scripts/list.sh
```

### Step 2: Present the output as a markdown table

Do NOT display the raw script output. Instead, read the results and render them as a markdown table:

```
📋 **Spec Backlog — {N} items**

| Priority | Slug | Created | Title |
|----------|------|---------|-------|
| {priority} | `{slug}` | {created} | {title} |
...
```

If the backlog is empty, display:

> 📭 Your backlog is empty.
>
> Add an item with: `/speckit-backlog-add {name}`

## Next Steps

- To add a new item: `/speckit-backlog-add {name}`
- To promote an item: `/speckit-backlog-promote {slug}`