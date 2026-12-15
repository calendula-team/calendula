# Contributing to Calendula

Calendula is built by a team of students, each pair owning one module end to end.
These are the team's working rules. The architecture and code rules that AI assistants
also follow are in [CLAUDE.md](CLAUDE.md); this file does not repeat them.

## License and Contributor License Agreement

Calendula is licensed under the [GNU AGPL-3.0](LICENSE). Before your first pull request can be
merged, you sign the [Contributor License Agreement](CLA.md) (CLA). This applies to everyone,
team members included. You keep the copyright in your work; the CLA lets the project lead
relicense the project later (for example to offer a commercial license) and promises that your
work stays available under the AGPL.

Signing is automated:

1. Open your pull request as usual. The CLA Assistant bot comments on it and the `cla` check
   fails until you sign.
2. Read [CLA.md](CLA.md), then post this comment on the pull request, exactly as written:
   `I have read the CLA Document and I hereby sign the CLA`
3. The bot records your signature in `signatures/cla.json` on the `cla-signatures` branch and
   the `cla` check turns green. You sign once; later pull requests pass automatically.

If the check does not update, comment `recheck`. Every commit in the pull request must be made
with an email address linked to your GitHub account, or the bot cannot match it to your
signature (check `git config user.email`).

The bot is the [CLA Assistant Lite](https://github.com/contributor-assistant/github-action)
GitHub Action, configured in [.github/workflows/cla.yml](.github/workflows/cla.yml). Its upstream
repository is archived but the pinned release still works. If it ever stops working, replace
it with a maintained fork; signatures already recorded in `signatures/cla.json` stay valid.

## Module ownership

Each module has one owning pair that builds it end to end: migration, domain, REST endpoint,
Angular screen and tests. Pairs rotate every few weeks; the outgoing pair hands over with a
short walkthrough and an updated module README.

## Backend first, frontend later

The team works mainly on the backend at the start: migrations, domain, REST endpoints and
tests. Each module's API is finished and tested before its screen is built.

The Angular frontend comes later. Students build it with AI help while taking an Angular course
at the same time. AI-generated frontend code follows the same rule as any other code: the
author must be able to explain every line.

| Module | Java package | DB schema | Angular feature folder | Stage |
| --- | --- | --- | --- | --- |
| Business | `app.calendula.business` | `business` | `features/business` | 0 (reference module) |
| Scheduling | `app.calendula.scheduling` | `scheduling` | `features/scheduling` | 1 |
| Booking | `app.calendula.booking` | `booking` | `features/booking` | 1 |
| Customers | `app.calendula.customers` | `customers` | `features/customers` | 1 |
| Notifications | `app.calendula.notifications` | `notifications` | none, backend only | 1 |
| Payments | `app.calendula.payments` | `payments` | `features/payments` | 3 |

Owner pairs are assigned in the GitHub issues of each module (label `module: <name>`).

A change in someone else's module goes through a PR that the module's owners review; they
have the final say. A change to an event or a public facade that breaks other modules also
needs an ADR.

## Branches and commits

- `main` is always deployable and changes only through pull requests.
- Branch names: `<type>/<issue-number>-<short-slug>`, for example
  `feat/42-booking-exclusion-constraint`. Types: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`.
- Commits follow [Conventional Commits](https://www.conventionalcommits.org/) with the module as
  scope: `feat(booking): reject overlapping bookings`. English, imperative mood, subject under
  72 characters.
- Keep pull requests small enough to review in one sitting. Split bigger work into several PRs.

## Merging

We keep a semi-linear history: rebase your branch on `main`, then merge with a merge commit.
We do not squash, so every commit on your branch ends up in `main`.

- Each commit follows the commit format and builds on its own. Tidy your commits with
  `git rebase -i` before asking for review.
- Before merging, bring the branch up to date: `git fetch origin && git rebase origin/main`,
  then `git push --force-with-lease`.
- The `main` ruleset allows only merge commits and requires an up-to-date branch, green
  `backend` and `cla` checks and 1 approval.
- Delete the branch after merging.

## Pull requests

Every PR links its issue and fills in the PR template: what changed, how it was tested, and
screenshots or a short clip for UI changes. Show that the change works, not only that it
compiles.

Review happens in layers, in this order:

1. **Author self-check:** the change works locally and is shown with tests and/or a demo.
2. **CI green:** build, all tests, module boundary test and formatting.
3. **AI review:** [CodeRabbit](https://www.coderabbit.ai/) reviews every PR automatically
   (configured in [.coderabbit.yaml](.coderabbit.yaml)); the author answers or fixes every
   comment. Reply to it in the PR with `@coderabbitai` to ask questions.
4. **Peer review:** one student from another pair approves. Changes in another module also need
   that module's owners.
5. **Lead review**, only for critical areas: domain model, bookings and the exclusion constraint,
   security and authentication, migrations that change existing data.
   [CODEOWNERS](.github/CODEOWNERS) requests it automatically for Booking (code and tests) and migrations.
   For other critical areas, request the lead yourself until those packages exist and get
   their own CODEOWNERS rule.

Authors must be able to explain every line of their PR, including AI-generated code. If they
can't, the PR goes back. Reply to every review comment; the reviewer resolves the thread.

Reviewers mark comments as blocking or as `nit:`, and ask questions rather than dictate.

## Tests

Every PR ships with tests that prove the change works.

| Level | Tool | Required for |
| --- | --- | --- |
| Unit | JUnit 5, AssertJ | Every domain change |
| Module boundary | Spring Modulith `ModularityTests` | Always on |
| Module integration | `@ApplicationModuleTest` + Testcontainers PostgreSQL | Every new endpoint, migration or event |
| Concurrency | JUnit 5 + Testcontainers | Booking and Scheduling |
| Contract | Pact | Stage 2 onward, once a module is extracted |
| Frontend unit | Vitest | Every screen |
| End to end | Playwright | Main flows, in CI once the frontend exists |

- Real PostgreSQL through Testcontainers, never H2.
- Every time-related feature has a test across a daylight saving change (Europe/Warsaw).
- Test names describe behaviour: `rejectsBookingThatOverlapsExistingOne()`.
- Coverage reporting with JaCoCo is planned (not set up yet) and will have no threshold.
  Reviewers check that the important paths are tested.
- A flaky test is fixed or deleted within a day, never left `@Disabled`.

## Code style

Formatting is automatic and checked in CI.

- Java: google-java-format through Spotless. Run `cd backend && ./mvnw spotless:apply` before pushing.
- TypeScript and Angular: ESLint (angular-eslint) and Prettier, once the frontend exists.
- The UI is translated (i18n) from the start, in English and Polish.

## Definition of Done

- Merged to `main` with green CI
- Tests cover the change, including daylight saving and concurrency where relevant
- Migration included and runs on a clean database
- API change reflected in the OpenAPI spec and the Angular client
- Module README or ADR updated if behaviour or a decision changed
- Personal data handled per GDPR: minimal fields, included in export and deletion
- Shown in the iteration demo

## Decisions

Significant decisions get a short ADR in `docs/adr/NNNN-title.md`, written by whoever proposes
the decision and merged in the same PR as the change.
