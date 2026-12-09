---
name: update-docs
description: Update all project documentation (README.md, README.ru.md, CLAUDE.md) to reflect the changes that happened since the last documentation update. Invoked by the user as /update-docs [optional hints about what changed].
effort: max
---

# /update-docs

Brings all project documentation in sync with the current state of the code and configuration.

## Documentation in scope

| File           | Language | Notes                                                          |
|----------------|----------|----------------------------------------------------------------|
| `README.md`    | English  | Primary readme                                                 |
| `README.ru.md` | Russian  | Must always mirror `README.md` (mandatory rule in `CLAUDE.md`) |
| `CLAUDE.md`    | English  | Project instructions: structure, commands, stack, conventions  |

`docs/plans/**` are historical records — do not rewrite them unless the user explicitly asks. `CLAUDE.local.md` holds personal
instructions — do not touch it without an explicit request.

## Steps

1. **Determine the base revision** — the last commit that touched documentation:

   ```bash
   git log --format=%H -1 -- README.md README.ru.md CLAUDE.md docs/
   ```

   If there is no such commit — treat all current files as changed.

2. **Collect the changes since the base:**

   ```bash
   git diff <base>..HEAD --stat   # committed changes
   git diff <base>..HEAD          # full committed diff
   git status --short             # uncommitted working-tree changes
   git diff                       # and git diff --cached for the working tree
   ```

   `$ARGUMENTS` (if not empty) may contain hints about what changed — treat them as a supplement, not a replacement for the diff.

3. **Identify the documented facts affected by the changes:** module structure and ports, Gradle commands/tasks, dependency and stack
   versions, API endpoints and request/response shapes, secrets handling (`secret.env`), Docker/compose, conventions (commits, indentation),
   and anything else the documentation mentions.

4. **Read the current documentation in full** (`README.md`, `README.ru.md`, `CLAUDE.md`), then update `README.md` (English): fix every
   outdated statement found in step 3. Keep the language switcher in the header intact.

5. **Mirror every change into `README.ru.md` in Russian** — the mandatory two-version rule. Same sections, same order, same switcher (link
   to `README.md`, bold «Русский»).

6. **Update `CLAUDE.md` if needed** — structure, commands, stack, ports, rules. English only, no mirror.

7. **Verify:**
    - Grep the documentation for the stale values from the diff (old ports, versions, commands, file paths) — nothing outdated remains.
    - Both READMEs have the same structure and switcher; English files contain no Cyrillic except the switcher label.
    - Never write real API keys or secrets into documentation — placeholders and template values only.
    - If commands changed, sanity-check that the referenced Gradle tasks exist (e.g. `./gradlew projects`).

8. **Report** to the user what was updated in each file and why. Do not commit unless asked (commit messages: short, imperative, no
   prefixes).

## Full review mode

If the user asks for a full review (or suspects the documentation is outdated beyond the base revision), ignore the base revision and
compare the documentation against the entire current codebase.
