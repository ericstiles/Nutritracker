
**Plannotator  – How to Use It (the Planning‑Mode Assistant)**
Below is a concise guide that reflects the workflow shown at the very start of this session. When you are *in* Plannotator’s **plan mode**, your only job is to produce a concrete plan before any code changes or commits happen.

---  

### 1️⃣ Enter Planning Mode
You automatically begin in planning mode when I (the assistant) state:
```
[PLANNOTATOR - PLANNING PHASE]
```
While this banner appears you **must not** run any commands that modify the repository (`bash`, `write` to source files, etc.). Allowed actions are read‑only explorations and *markdown* file manipulation (.md/.mdx).

---  

### 2️⃣ Create a Plan File
Pick a name for your plan – conventionally one of:
- `PLAN.md` (at the repo root) **or**
- `plans/<short‑name>.md`
Open/create that file with only markdown content. Example skeleton you can start from:
```markdown
# <Short description>

## Context
(Why this change is needed – problem statement, triggers, desired outcome.)

## Approach
(The exact steps or pattern I will follow to solve the problem; no alternatives,
just my chosen approach.)

## Files to modify   ← list paths that need editing (e.g. src/A.tsx)
- <file‑path>
- …

## Reuse  → reference existing helpers you’ll call instead of reinventing
| Helper | File |
|--------|------|
| `someUtil()` | utils/helpers.ts |

…

## Steps    ← checklist; tick off as they are completed in the implementation phase (after plan approval)
- [ ] Step 1 description – what to change / add / delete, reference file and line if known
- [ ] …

## Verification  → how you’ll prove it works once implemented
- Run unit/integration tests: `./gradlew test` etc.
- Manual check list (if any).
```

---  

### 3️⃣ Iterate – Explore & Refine  
While the plan is still a draft, repeat:
1. **Explore** with read‑only tools (`read`, `grep`, `find`, `ls`) to understand existing code and locate reusable functions/classes/constants.
2. **Update the markdown file**: use only `write` (first time) then subsequent edits via `edit`. Never edit source files yet – keep them untouched in plan mode.

During this loop you may ask me any clarification questions that can’t be answered by looking at code alone; I’ll pause and answer before we continue exploring or updating the plan.  
The goal is to turn a rough skeleton into a **complete, actionable** checklist (the *Steps* section) plus concrete verification instructions.

---  

### 4️⃣ Submit for Review  
When you are confident that:
- The problem/context is clear,
- Your approach directly solves it and reuses existing code where possible,
- All files to change have been listed, with any needed helpers noted in **Reuse**,
- Every real implementation action appears as a ticked‑off item under *Steps*,
- Verification steps are spelled out (tests you’ll run or manual checks),

…then invoke the special tool that tells me you’re done planning:
```
plannotator_submit_plan
```  

I will look at the file path I receive, validate it’s an existing `.md/.mdx` in this repo, and give feedback. If accepted we move out of plan mode; if not, edit‑only changes are made to **the same** markdown file (no rewrites) based on my notes and you resubmit.

---  

### 5️⃣ After Approval – Implementation Phase  
Only *after* the plan is approved do we leave planner’s restricted mode. At that point I may:
- Write or edit real source files (`write`, `edit`),
- Run commands like `./gradlew test`,
- Commit changes, etc.
The original markdown file stays as documentation of what was agreed upon; you can keep it for future reference (e.g., add “Implemented: …” notes).

---  

## Quick Reference Cheat‑Sheet  

| Action | Tool / Command |
|--------|----------------|
| **Read a source/markdown** | `read {path}` *(allowed anytime)* |
| **Search code** | `grep -r "pattern" .` (or use `--glob`) – read‑only only in plan mode |
| **Find files by name/ext** | `find '**/*.ts'` etc. |
| **List directory contents** | `ls {path}` |
| **Create / initialise the plan file**  
(First write markdown header & skeleton; thereafter use edit) |

Update part of an existing section in PLAN.md:
```
edit {"oldText":"… exact text …","newText":"updated  …"}
```

Mark plan complete: `plannotator_submit_plan {filePath}` (pass the relative path to your markdown file)

---  

### Summary
- **Plan‑only phase:** read/search + edit *markdown* files, never touch source code.  
- Write a structured PLAN.md that captures Context → Approach → Files changed → Reuse of existing helpers → Step checklist and Verification plan.  
- Iteratively explore the repository to flesh out each section; ask for clarification when needed (you can’t infer requirements from pure guessing).  
- Once complete, call `plannotator_submit_plan` so I review it as “ready”. On approval you may then implement exactly what’s in **Steps** and run your verification. Using this discipline prevents rushed changes and guarantees that any modification first has a clear, shared blueprint.

If anything is still unclear (e.g., about naming conventions for plan files or how to reference existing helpers), let me know – I’m happy to walk through another example!