# Your first pull request

This page takes you from nothing to an open pull request. You do not need to know Git yet; the Git and GitHub
SkillLab (GIT-01) comes after CJ-01 and explains everything you do here. Pick **one** of the two ways:

- **[A. In the browser](#a-in-the-browser-no-git-needed)**, about 10 minutes, nothing to install. Use it for
  your participant file.
- **[B. On the command line](#b-on-the-command-line)**, about 15 minutes the first time. Use it for homework
  with code and tests, because you must run the build before you push.

The example is CJ-01 homework 1: add the file `participants/<your-github-username>.md` with a few lines about
yourself. Everyone adds a different file, so no two pull requests ever collide.

Wherever this page says `asharao`, write your own GitHub username, in lower case.

---

## A. In the browser (no Git needed)

You do not have write access to the batch repository, so GitHub makes a copy of it under your account (a
**fork**), saves your change there, and offers a pull request back. You do not have to fork first; GitHub does
it when you save.

1. **Open the repository.** Go to `https://github.com/deesha-tech/shopcentral-dec-2026-foundations` and sign in. You see the file
   list with `participants`, `src`, `pom.xml` and this guide's `README.md` rendered underneath.

2. **Open the folder.** Click **participants** in the file list. You see `README.md` and the files of the
   people who were faster than you.

3. **Start a new file.** Above the file list, on the right, click **Add file**, then **Create new file**.

   - If GitHub shows a banner saying *"You're making changes in a project you don't have write access to"* and
     a button **Fork this repository**, click it. GitHub creates the fork and opens the same editor in it.

4. **Name the file.** In the box at the top that already reads `shopcentral-dec-2026-foundations / participants /`, type
   `asharao.md`. Check the path above the editor: it must end in `participants/asharao.md`. If you typed a `/`
   by mistake, GitHub made a folder; press Backspace to undo it.

5. **Write the content.** Copy the template from `participants/README.md` into the large editor box and fill it
   in. The **Preview** tab above the box shows how it will look.

6. **Commit the change.** Click the green **Commit changes...** button at the top right. A dialog opens:

   - **Commit message:** `CJ-01 HW 1: add asharao's participant file`
   - **Extended description:** leave it empty.
   - If the dialog offers a choice of branch, choose **Create a new branch for this commit and start a pull
     request** and name it `cj-01/hw-1-participant-asharao`. If it offers only **Propose changes**, GitHub names
     the branch in your fork `patch-1` by itself; that is fine for this homework.
   - Click **Propose changes**.

7. **Open the pull request.** GitHub shows the *Comparing changes* page: on the left `base repository:
   deesha-tech/shopcentral-dec-2026-foundations`, `base: main`; on the right your fork and your branch. Below it, a green
   *"Able to merge"* and your one new file. Click **Create pull request**.

8. **Fill in the description.** The box is pre-filled from the pull-request template. Replace the comments:

   - *What changed:* `Adds my participant file.`
   - *Ticket:* `Closes #N`, where `N` is the number of the CJ-01 homework 1 issue in the **Issues** tab.
   - *How I tested it:* `Checked the preview; one new file, nothing else changed.`
   - Tick the checklist boxes that apply by replacing `[ ]` with `[x]`.

   Click **Create pull request**.

9. **Watch the build.** At the bottom of the pull request a box *"Some checks haven't completed yet"* shows
   **Build / build** with a yellow dot. After a minute or two it turns into a green tick. If it says *"Workflow
   awaiting approval"*, that is GitHub's protection for first-time contributors: the trainer approves it.

10. **Done.** Two classmates review it, the trainer merges it, and the file appears on `main` with your name in
    the history.

**To change something after opening:** open your file in **your fork** on your branch (the branch menu at the top
left of the file list), click the pencil icon, edit, and commit to the same branch. The pull request updates
itself.

---

## B. On the command line

You need Git, a JDK 17 or newer, and a terminal. On Windows use Git Bash, or PowerShell with `mvnw.cmd` instead
of `./mvnw`.

### Once: clone the batch repository, fork it, and add your fork

The session guides use these two remotes: `origin` is the batch repository, where each session's starter
arrives, and `fork` is your copy, where your homework goes.

1. **Clone the batch repository** (skip this if you already did, as in `SETUP.md`):

   ```bash
   git clone https://github.com/deesha-tech/shopcentral-dec-2026-foundations.git
   cd shopcentral-dec-2026-foundations
   ```

2. **Fork.** On `https://github.com/deesha-tech/shopcentral-dec-2026-foundations`, click **Fork** at the top right, keep the name,
   and click **Create fork**. You now have `https://github.com/asharao/shopcentral-dec-2026-foundations`.

3. **Add your fork** as a remote called `fork`:

   ```bash
   git remote add fork https://github.com/asharao/shopcentral-dec-2026-foundations.git
   git remote -v        # origin = the batch repository, fork = your fork
   ```

   The first push asks you to sign in. Git Credential Manager (installed with Git for Windows and with
   GitHub Desktop) opens a browser window; on macOS and Linux, `gh auth login` from the GitHub CLI sets this up.
   GitHub no longer accepts your account password on the command line.

### Every homework: sync, branch, change, build, push, open

```bash
# 1. Start from the batch's latest main
git switch main
git pull

# 2. A branch for this ticket
git switch -c cj-01/hw-1-participant-asharao

# 3. Make the change (here: copy the template and edit it)
cp participants/README.md participants/asharao.md     # then edit participants/asharao.md

# 4. Build, exactly as the pull request's check will
./mvnw -B verify

# 5. Look at what you are about to commit: only your files
git status
git diff

# 6. Commit and push
git add participants/asharao.md
git commit -m "CJ-01 HW 1: add asharao's participant file" -m "Closes #N"
git push -u fork HEAD
```

The push prints a link: `Create a pull request for 'cj-01/hw-1-participant-asharao' on GitHub by visiting: ...`.
Open it, check that the base is `deesha-tech/shopcentral-dec-2026-foundations` `main`, fill in the template and click **Create pull
request**. With the GitHub CLI you can instead run:

```bash
gh pr create --repo deesha-tech/shopcentral-dec-2026-foundations --base main --fill --web
```

### Cloned your fork as `origin` instead?

That works too; only the names differ. Add the batch repository once as `upstream`, then start each homework with
these lines instead of `git pull`, and push to `origin` instead of `fork`:

```bash
git remote add upstream https://github.com/deesha-tech/shopcentral-dec-2026-foundations.git     # once

git switch main
git fetch upstream
git merge --ff-only upstream/main
git push origin main
```

### Changing a pull request after review

Commit on the same branch and push again. Do not open a second pull request.

```bash
git add -A
git commit -m "CJ-02 HW 1: name the unit in the rejection message"
git push
```

---

## Rules that keep everyone's pull requests mergeable

- **Touch only the files the ticket lists.** Homework lives in new files. If you think a course file needs a
  change, say so in the pull-request description; do not change it.
- **One ticket, one branch, one pull request.**
- **Run `./mvnw verify` before you push** a change to code. A red build is the first thing a reviewer sees.
- **Never commit `target/`, IDE folders or secrets.** `.gitignore` already excludes the first two.

## When something goes wrong

| What you see | What to do |
|---|---|
| `Permission to deesha-tech/shopcentral-dec-2026-foundations.git denied` | You pushed to the batch repository, not your fork. Push with `git push -u fork HEAD`; `git remote -v` must show your username for `fork`. |
| `fatal: 'fork' does not appear to be a git repository` | Add your fork once: `git remote add fork https://github.com/<your-username>/shopcentral-dec-2026-foundations.git`. |
| `git pull` refuses, or `! [rejected] main -> main (non-fast-forward)` | You committed on `main`. Run `git switch -c my-work`, `git switch main`, then `git reset --hard origin/main` (with a fork as `origin`: `git reset --hard upstream/main`, then `git push --force-with-lease origin main`). |
| The pull request shows dozens of changed files | Your branch started from an old `main`, or from a `cj-NN/setup` branch. Update `main` (`git switch main && git pull`), then `git rebase main` on your branch, or ask the trainer. |
| *"This branch has conflicts"* | You changed a file someone else changed. Homework never needs that; check *files you may touch* in the ticket. |
| *"Workflow awaiting approval"* | Normal for your first pull request. The trainer approves the run. |
| `./mvnw: Permission denied` | `chmod +x mvnw`, or `sh mvnw verify`. |
