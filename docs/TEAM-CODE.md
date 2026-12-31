# Three branches, one project

These are starting code examples for your team. Read, test and adapt your part before committing it. Follow your event's rules on acknowledging generated code. No remote Git actions were taken.

## Already cloned

Open the existing repository root in VS Code, where the starter README and docs folder are. Open Terminal > New Terminal and run `git status -sb` and `git branch --show-current`. Check your branch in the table. Save your existing work before switching. If your branch already exists, run `git switch` with its name. Use `git switch -c` only to create a missing branch from updated develop.

| Member | Branch | Files to copy from the Code folder in your download | Reviewer |
|---|---|---|---|
| 1 | feature/application | frontend, services/application, docs/RUN.md, docs/TEAM-CODE.md, tools/check-flow.mjs | 2 |
| 2 | feature/credit-rating | services/credit-rating and frontend/src/features/decision | 3 |
| 3 | feature/card-pin | services/card and frontend/src/features/card | 1 |

Copy the **contents** of Code to the repository root, keeping their relative paths. For example, the file should be services/card/pom.xml. If you created any files previously, compare and merge them in the editor before replacing anything. Keep all .mvn directories with their wrappers. Do not copy the compiled Demo, dependency folders, databases or ZIP files. No need to generate a Vite or Initializr project again.

## Member 1

Check the React build. If you have the original starter kit, you can also run `java tools/Demo.java` from the root in one terminal, then `npm.cmd run simulator` in frontend in a second terminal. Try the unedited Platinum sample. This checks submission while other branches are unfinished. For the actual three-service application, use `npm.cmd run dev`.

```powershell
cd frontend
npm.cmd ci
npm.cmd run build
cd ..
git add frontend/
git diff --cached --stat
git commit -m "feat(web): add a validated React application form and API client"
git push -u origin HEAD
```

Open a pull request into develop for the shared web setup. Keep the branch until all of your changes are ready or make a fresh branch from updated develop after the first merge. Run the following from the repository root.

```powershell
cd services/application
.\mvnw.cmd test
cd ../..
git add services/application/
git commit -m "feat(application): persist submissions and route decisions by session"
git add docs/RUN.md docs/TEAM-CODE.md tools/check-flow.mjs
git commit -m "test: add a local end-to-end check and team run guide"
git push -u origin HEAD
```

## Member 2

Run the rating tests. Review why two cards override a high salary and why a stored score takes priority.

```powershell
cd services/credit-rating
.\mvnw.cmd test
cd ../..
git add services/credit-rating/
git diff --cached --stat
git commit -m "feat(rating): calculate and persist scores with rule tests"
git add frontend/src/features/decision/
git commit -m "feat(decision): show the credit limit or document review"
git push -u origin HEAD
```

## Member 3

Run the card tests. Verify duplicate issuance returns the existing ID and a second attempt cannot reuse a completed first-time PIN.

```powershell
cd services/card
.\mvnw.cmd test
cd ../..
git add services/card/
git diff --cached --stat
git commit -m "feat(card): issue a single demo card and audit first-time PIN setup"
git add frontend/src/features/card/
git commit -m "feat(card-ui): verify demo credentials and confirm a new PIN"
git push -u origin HEAD
```

## Bring the work together

Only commit after the corresponding checks pass. Select **develop** as the base of each pull request. Each member reviews one teammate. Merge shared React setup first. When your current work is committed, bring it into your feature branch with `git fetch origin` then `git merge origin/develop`. Build the combined frontend with `npm.cmd ci` and `npm.cmd run build` inside frontend. Complete the first-round pull requests, then follow RUN.md and run the API checks on develop before proposing a merge to main.

The number of commits can differ. Review effort, test quality and understanding together. The compiled demo is for trying the project without waiting for everyone's commits.
