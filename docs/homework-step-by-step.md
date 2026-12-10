# Your homework, step by step: from the ticket to the pull request

This page walks you through one homework from start to finish. The example is CJ-03 homework 1,
[#46](https://github.com/deesha-tech/shopcentral-dec-2026-foundations/issues/46), product counts for the category
menu. Every other homework goes the same way: only the ticket number, the branch name and the files change.

Run the commands in a terminal (Git Bash on Windows). Wherever you see `asharao`, use your own GitHub username.

| Step | What you do | Where | How often |
|---|---|---|---|
| 1 | Fork the repository | GitHub, in the browser | Once |
| 2 | Clone it and connect your fork | Terminal | Once |
| 3 | Read the ticket | GitHub, the **Issues** tab | Every homework |
| 4 | Pull the latest code | Terminal | Every homework |
| 5 | Create the ticket's branch | Terminal | Every homework |
| 6 | Write the code and the tests | Your editor | Every homework |
| 7 | Build | Terminal | Every homework |
| 8 | Commit | Terminal | Every homework |
| 9 | Push to your fork | Terminal | Every homework |
| 10 | Open the pull request | GitHub, in the browser | Every homework |
| 11 | Answer the reviews | GitHub and terminal | Until it is approved |

---

## Step 1 · Fork the repository (once)

A fork is your own copy of the repository on GitHub. You can't push to the batch's repository, but you can
push to your fork, and you open pull requests from it.

1. Sign in to GitHub and open `https://github.com/deesha-tech/shopcentral-dec-2026-foundations`.
2. Click **Fork** at the top right.
3. Keep the name as it is and click **Create fork**.

You now have `https://github.com/asharao/shopcentral-dec-2026-foundations`.

---

## Step 2 · Clone and connect your fork (once)

**Already cloned the repository in CJ-01?** Skip the `git clone` and `cd` lines: go into that folder and run
only the `git remote add fork` line.

```bash
cd ~
git clone https://github.com/deesha-tech/shopcentral-dec-2026-foundations.git shopcentral
cd shopcentral
git remote add fork https://github.com/asharao/shopcentral-dec-2026-foundations.git
git remote -v
```

`git remote -v` must show four lines:

```text
fork    https://github.com/asharao/shopcentral-dec-2026-foundations.git (fetch)
fork    https://github.com/asharao/shopcentral-dec-2026-foundations.git (push)
origin  https://github.com/deesha-tech/shopcentral-dec-2026-foundations.git (fetch)
origin  https://github.com/deesha-tech/shopcentral-dec-2026-foundations.git (push)
```

- **`origin`** is the batch's repository. You **pull** from it.
- **`fork`** is your fork. You **push** to it.

---

## Step 3 · Read the ticket

Open the **Issues** tab and filter by the label `homework`. Open your ticket (#46 in this example) and note
four things:

| In the ticket | In #46 | You use it in |
|---|---|---|
| **Branch** | `cj-03/hw-1-category-counts-<your-github-username>` | Step 5 |
| **Files you may touch** | `CategoryProductCounts.java` and `CategoryProductCountsTest.java` | Step 6: change nothing else |
| **Acceptance criteria** | the seven `Given … then …` lines | Step 6: one test for each |
| The issue number | `#46` | Steps 8 and 10: `Closes #46` |

Read the **Hints** too. They point at the method or the collection that makes the task short.

---

## Step 4 · Pull the latest code

Always start from an up-to-date `main`, never from your class branch.

```bash
git status          # must say "nothing to commit, working tree clean"
git switch main
git pull
```

**`git status` shows changes?**
- To keep them, commit them on the branch you are on: `git add -A && git commit -m "wip"`.
- To throw them away: `git restore . && git clean -fd`.

---

## Step 5 · Create the ticket's branch

Use exactly the name the ticket gives, with your username at the end:

```bash
git switch -c cj-03/hw-1-category-counts-asharao
git branch          # the * is on your new branch
```

---

## Step 6 · Write the code and the tests

Create only the files the ticket lists. For #46 these are:

- `src/main/java/com/shopcentral/monolith/catalog/application/CategoryProductCounts.java`
- `src/test/java/com/shopcentral/monolith/catalog/application/CategoryProductCountsTest.java`

Then:
- Write one test for each acceptance criterion, so the tests read like the ticket.
- Use the signatures the ticket gives (constructor and method), word for word. Reviewers and the next
  session's code rely on them.
- Don't change course files such as `CategoryTree`, `Product` or `ProductIndex`. Later sessions change them,
  and your pull request would clash.

---

## Step 7 · Build

```bash
./mvnw test -Dtest=CategoryProductCountsTest     # just your tests, while you work
./mvnw verify                                    # everything, before you commit; Windows: mvnw.cmd verify
```

`./mvnw verify` must end with `BUILD SUCCESS`. Copy the `Tests run: …` line: the pull request asks for it.

---

## Step 8 · Commit

```bash
git status                       # only the ticket's files should be listed
git add -A
git commit -m "CJ-03 HW 1: count products per category, each once per subtree" -m "Closes #46"
```

- The subject line starts with the session and the homework, `CJ-03 HW 1:`, then says what the change does.
- The second line, `Closes #46`, links the commit to the ticket.

---

## Step 9 · Push to your fork

```bash
git push -u fork HEAD
```

Git prints a link like
`https://github.com/asharao/shopcentral-dec-2026-foundations/pull/new/cj-03/hw-1-category-counts-asharao`.
Open it.

**Got `Permission denied` or `403`?** You pushed to `origin`. Push to `fork` instead, as above.

---

## Step 10 · Open the pull request

On the page the link opens:

1. **Check the bar at the top.** It must read **base repository: `deesha-tech/shopcentral-dec-2026-foundations`**,
   **base: `main`** ← **head repository: `asharao/shopcentral-dec-2026-foundations`**,
   **compare: `cj-03/hw-1-category-counts-asharao`**. If the base is your own fork, change it.
2. **Title:** the same as your commit's subject, for example `CJ-03 HW 1: count products per category, each
   once per subtree`.
3. **Fill in the template:**
   - *What changed:* one to three sentences, in the ticket's words.
   - *Ticket:* `Closes #46`.
   - *How I tested it:* the `./mvnw verify` line from step 7, and the test class you added.
   - *Checklist:* tick each line that is true.
4. Click **Create pull request**.

The build runs on GitHub within a few minutes. A green tick means it passed. A red cross means it failed:
click **Details**, read the first error, then fix it as in step 11.

With the GitHub CLI you can do steps 9 and 10 in one go:

```bash
git push -u fork HEAD
gh pr create --repo deesha-tech/shopcentral-dec-2026-foundations --base main --fill
```

---

## Step 11 · Answer the reviews

Two classmates and the trainer review your pull request. When a comment asks for a change:

```bash
git switch cj-03/hw-1-category-counts-asharao    # your homework branch
# make the change
./mvnw verify
git add -A
git commit -m "CJ-03 HW 1: answer the review"
git push                                          # the pull request updates itself
```

Then reply to the comment on GitHub ("Done in <commit>", or why you chose otherwise) and click **Resolve
conversation**. Don't open a second pull request.

**Your turn to review someone else's:**

```bash
gh pr checkout <number> --repo deesha-tech/shopcentral-dec-2026-foundations
./mvnw verify
git switch main                                   # back to your own work
```

Read `docs/review-checklist.md` before you write your first review.

---

## Quick fixes

| Problem | Fix |
|---|---|
| You committed on `main` by mistake | `git switch -c cj-03/hw-1-category-counts-asharao` (your commits move with you), then `git switch main && git reset --hard origin/main` |
| `git pull` says *Not possible to fast-forward* | Same as above: you have commits on `main`. |
| You touched a file the ticket doesn't list | `git restore --source=origin/main -- <file>`, then commit |
| The pull request goes into your own fork | Close it, then open a new one with **base repository** set to `deesha-tech/…` |
| Your pull request shows *This branch has conflicts* | `git switch main && git pull`, `git switch <your branch>`, `git merge main`, fix the files Git names, `./mvnw verify`, commit, `git push` |
| `fork` remote missing | `git remote add fork https://github.com/<you>/shopcentral-dec-2026-foundations.git` |

## The whole thing on one screen

```bash
git switch main && git pull
git switch -c cj-03/hw-1-category-counts-asharao
# write the code and the tests the ticket asks for
./mvnw verify
git add -A
git commit -m "CJ-03 HW 1: <what it does>" -m "Closes #46"
git push -u fork HEAD
# open the link it prints → base: deesha-tech/… main → fill in the template → Create pull request
```
