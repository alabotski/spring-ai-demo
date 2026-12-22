---
name: commit-and-pr
description: Verify the build and tests, then commit the current changes, push the branch to GitHub, and open a pull request against main. Invoked by the user as /commit-and-pr [optional hints about the commit message].
effort: max
---

# /commit-and-pr

Runs the full verification, commits the changes with a concise message, pushes the branch, and opens a pull request against `main`.

## Steps

1. **Verify the build and tests** — run:

   ```bash
   ./gradlew clean build check
   ```

   If the command fails — STOP. Report the failure to the user and do not commit, push, or open a PR.

2. **Analyze the changes** compared to `main`:

   ```bash
   git status --short
   git diff main...HEAD          # committed changes on the branch
   git diff                    # uncommitted working-tree changes
   git diff --cached            # staged changes
   git log main..HEAD --oneline # commits already on the branch
   ```

   `$ARGUMENTS` (if not empty) may contain hints about the commit message — treat them as a supplement, not a replacement for the diff.

3. **Ensure we are on a feature branch** (never commit directly to `main`):
    - If the current branch is `main` — create a new branch, e.g. `git checkout -b <feature-branch>`.
    - Derive the branch name from the changes (short, kebab-case).

4. **Create the commit:**
    - Stage the changes: `git add -A` (or stage selectively if the user asks).
    - Write a short, imperative commit message (no prefixes, per `CLAUDE.md`): e.g. `Add support prompt & question`.
    - Commit: `git commit -m "<message>"`.

5. **Push the branch:**

   ```bash
   git push -u origin <feature-branch>
   ```

6. **Open a pull request against `main`:**

   ```bash
   gh pr create --base main --head <feature-branch> --title "<title>" --body "<body>"
   ```

   The title and body should summarize the changes.

7. **Report** the PR URL to the user.

## Rules

- Never commit or push if the build/tests fail.
- Never force-push or push to `main` directly.
- Commit messages: short, imperative, no prefixes.
