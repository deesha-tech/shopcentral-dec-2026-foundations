# Daily commands

The Git commands you run in this course, in the order you need them. Run them in a terminal (Git Bash on
Windows) from your copy of the repository. Replace `<you>` with your GitHub username.

This repository is `deesha-tech/shopcentral-dec-2026-foundations` (CJ-01 to CJ-04, public).

Your copy has two remotes:

| Remote | Points to | You use it to |
|---|---|---|
| `origin` | `deesha-tech/shopcentral-dec-2026-foundations`, the batch's repository | pull each session's code (you can read it, not push to it) |
| `fork` | `<you>/shopcentral-dec-2026-foundations`, your fork | push your branches and open pull requests |

---

## 1. Once: get set up

0. **No invitation needed.** The repository is public; a GitHub account is enough.

1. **Fork it.** Open `https://github.com/deesha-tech/shopcentral-dec-2026-foundations`, click **Fork** at the top right, keep the name,
   then click **Create fork**.
2. **Clone the batch's repository and connect your fork:**

   ```bash
   cd ~
   git clone https://github.com/deesha-tech/shopcentral-dec-2026-foundations.git shopcentral
   cd shopcentral
   git remote add fork https://github.com/<you>/shopcentral-dec-2026-foundations.git
   git remote -v            # origin and fork, two lines each
   ./mvnw verify            # Windows: mvnw.cmd verify. Must end with BUILD SUCCESS
   ```

**Already cloned it in CJ-01?** Keep that folder. Only add your fork once with the `git remote add fork` line above, if `git remote -v` does not show it yet.

---

## 2. Before every class: bring in the session's code

The trainer merges the session's starter (a pull request labelled `setup`) the evening before. Then:

```bash
git status               # must say "nothing to commit"; if not, see section 6
git switch main
git pull                 # brings in today's starter
./mvnw verify            # green: the new tests are there, disabled until each lab enables them
```

Open the session on the learning portal. Its Hands-on Lab tab is written for exactly this code.

---

## 3. In class: one branch for the session's labs

```bash
git switch -c cj-NN/<topic>          # e.g. cj-04/price-types; the setup pull request names it
```

For each lab, follow the guide's steps. Each lab says which file to open and where the `TODO(lab-x.y)` marker is.

```bash
# Verify: remove @Disabled from the test the guide names, then run it
./mvnw test -Dtest=StoreContextApiTest      # one test class
./mvnw verify                            # everything, before you commit

git add -A
git commit -m "CJ-04 Lab 1: channels behind an interface"
```

At the end of the class, back up your work to your fork:

```bash
git push -u fork HEAD
```

You never open a pull request for class work. Tomorrow's starter already holds the finished session.

---

## 4. Homework: one branch per ticket, one pull request

Every homework ticket (in the **Issues** tab, label `homework`) names its branch and the files you may touch. The first time, follow
[`homework-step-by-step.md`](homework-step-by-step.md): the same commands, with every screen explained.

```bash
git switch main
git pull                                            # start from the latest code
git switch -c cj-04/hw-1-french-tva-<you>           # the branch the ticket names

# write the code and its tests, then
./mvnw verify                                       # must be green
git add -A
git commit -m "CJ-04 HW 1: a TaxStrategy for France" -m "Closes #N"
git push -u fork HEAD
```

`git push` prints a link: open it, check the pull request goes **into `deesha-tech/shopcentral-dec-2026-foundations`, `main`**, fill in the
template and keep `Closes #N` (N is the ticket number). With the GitHub CLI you can do the same with
`gh pr create --repo deesha-tech/shopcentral-dec-2026-foundations --base main --fill`.

**After a review asks for changes:** stay on the same branch, fix, commit, push. The pull request updates itself.

```bash
git switch cj-04/hw-1-french-tva-<you>
./mvnw verify
git commit -am "CJ-04 HW 1: answer the review"
git push
```

**Reviewing a classmate's pull request:**

```bash
gh pr checkout <number> --repo deesha-tech/shopcentral-dec-2026-foundations
./mvnw verify
git switch main                                     # back to your own work afterwards
```

---

## 5. The next day

Your class branch stays as it is, and you don't merge it anywhere. Start again from section 2. `main` now holds
the finished session plus the next starter.

```bash
git switch main
git pull
git branch                         # your old branches are still there if you want to look back
```

---

## 6. When something goes wrong

| You see | What it means | Do this |
|---|---|---|
| `git switch main` refuses: *your local changes would be overwritten* | You have uncommitted edits | Keep them: `git add -A && git commit -m "wip"`. Throw them away: `git restore . && git clean -fd` |
| `git pull` says *Not possible to fast-forward* or opens an editor | You committed on `main` by mistake | `git switch -c my-work` (saves the commits), then `git switch main && git reset --hard origin/main` |
| `git push` says *Permission denied* or *403* | You pushed to `origin` (read-only) | Push to your fork: `git push -u fork HEAD` |
| `Repository not found` | The repository name is mistyped | Check the URL, and sign in to GitHub with the account the trainer has |
| The build fails right after `git pull` | You are not on `main`, or an old file is in the way | `git switch main && git status`; ask in class before deleting anything |
| A test you did not enable fails | A lab marker you skipped | Run the one test: `./mvnw test -Dtest=<Name>Test` and read the first failure |

---

## The short version

```bash
# every class
git switch main && git pull && ./mvnw verify
git switch -c cj-NN/<topic>
# labs: edit, remove @Disabled, ./mvnw verify, git commit -am "CJ-NN Lab n: ..."
git push -u fork HEAD

# every homework
git switch main && git pull
git switch -c cj-NN/hw-n-<topic>-<you>
./mvnw verify && git add -A && git commit -m "CJ-NN HW n: ..." -m "Closes #N"
git push -u fork HEAD               # then open the link it prints
```
