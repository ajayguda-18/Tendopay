# One repository, three owners

Everyone writes a UI, Java logic, tests and a short run note for their module. Use each person's own account and Git identity. The examples below are proposed commit messages for work each person actually completes. Split or combine changes when sensible. Compare effort at each check-in and move work if someone is blocked.

## Set up once

**For a new empty remote**, Member 1 creates the shared repository and invites the other two as collaborators. Open PowerShell inside the extracted folder that contains README.md. Replace the placeholder URL before running these commands.

```powershell
git init -b main
git add README.md docs api tools .env.example .gitignore
git diff --cached --stat
git commit -m "chore: add team plan and local API examples"
git remote add origin https://github.com/OWNER/REPOSITORY.git
git push -u origin main
git switch -c develop
git push -u origin develop
```

**For an existing repository**, keep its history. Skip the initialization block. Clone it or use an up-to-date working copy. If develop is missing, create it from the updated default branch and push it once. Create `chore/api-examples` from develop and copy in the starter files. Merge existing README and ignore rules by hand. Keep the relative paths of tools and api together. Submit a pull request into develop. No force push is needed.

## Start on each laptop

Members 2 and 3 clone once. Member 1 continues in the existing working copy.

```powershell
git clone https://github.com/OWNER/REPOSITORY.git
cd REPOSITORY
```

Everyone runs the next commands. Check that Git displays your own name and email. Choose your own branch from the table in the README. The example uses Member 2.

```powershell
git config user.name
git config user.email
git switch develop
git pull --ff-only origin develop
git switch -c feature/credit-rating
```

## First pull requests

Make one small working change at a time. These first branches can start together. Keep your files in the paths below. Member 1 owns the shared routes, dependency manifests, lockfile, and gateway. Member 3 owns the root Compose file. If a shared file needs a change, coordinate it in the pull request.

### Member 1 • feature/application

Work in `frontend/src/features/application/`, `services/application/` and `gateway/`.

- [ ] `chore(web): scaffold React and add the shared API client`
- [ ] `feat(application): validate and submit the customer form`
- [ ] `feat(application): save applications and return a tracking ID`

Create a small initial pull request for the shared React setup as soon as it runs. Members 2 and 3 can start Java work while they wait. If this branch is merged early, start a fresh branch from updated develop for the remaining changes.

### Member 2 • feature/credit-rating

Work in `frontend/src/features/decision/` and `services/credit-rating/`.

- [ ] `feat(rating): reuse saved scores and calculate missing scores`
- [ ] `test(rating): cover salary boundaries and card count precedence`
- [ ] `feat(decision): map scores to limits and display application status`

Use a test double for the score repository while the database starts up. Give Member 3 one approved example and one documents-required example.

### Member 3 • feature/card-pin

Work in `frontend/src/features/card/`, `services/card/` and `services/pin/`.

- [ ] `feat(card): issue one demo card per approved application`
- [ ] `feat(pin): validate first-time setup and record an audit event`
- [ ] `feat(card-ui): show masked card details and PIN setup form`

Test the card service with Member 2's sample decision. Ensure it does nothing when more documents are required.

## Commit and review

After a working change, run your tests and stage only the relevant files. This example assumes Member 2 has created the rating service.

```powershell
git status
git add services/credit-rating/
git diff --cached
git commit -m "feat(rating): reuse saved scores and calculate missing scores"
git push -u origin HEAD
```

Open a pull request targeting develop and request the reviewer listed in the README. Include the tests run and one example response or UI screenshot with synthetic data. To bring merged work into a feature branch, commit your work first, then run `git fetch origin` and `git merge origin/develop`. Resolve conflicts together and rerun the tests.

## Integration round

After your first pull request merges, create the next branch from updated develop. Agree on the event fields in API.md before implementing producers or consumers.

| Member | New branch | Proposed commits |
|---|---|---|
| 1 | `feature/application-integration` | `feat(gateway): route customer APIs and connect test identity checks` • `test(application): verify validation and notification failures` • `feat(email): send sandbox decision notifications` |
| 2 | `feature/rating-integration` | `feat(rating): persist decisions and isolate sandbox score lookup` • `feat(events): publish decision events through Kafka` • `test(events): cover missing scores and provider timeouts` |
| 3 | `feature/card-integration` | `build: add local Compose configuration` • `feat(card): connect the optional test issuer` • `test(pin): prevent duplicate cards and repeated setup` |

Merge shared setup first. Then integrate submission, decision, and card/PIN in that order. Keep optional provider adapters isolated so missing credentials do not block the local demo. Each teammate documents how to run and test their part.

## Before merging develop into main

- [ ] Member 1 submits a valid application and a negative salary. Only the valid request triggers scoring.
- [ ] Member 2 demonstrates all four score outcomes, both salary boundaries and a saved score.
- [ ] Member 3 demonstrates one card per approval, no card for pending documents, a failed PIN attempt, one successful change, one audit entry and a blocked repeat.
- [ ] Everyone tests the combined flow using the actual React and Spring Boot services. Stop the simulator first. Check persistence after restart and use a test account to verify ownership checks.
- [ ] Review staged changes for secrets and personal data. Merge via a reviewed pull request from develop to main.
