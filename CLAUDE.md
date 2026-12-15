# CLAUDE.md

Calendula is an open-source appointment booking system for small service businesses.
It is a Spring Modulith modular monolith (Java 21, Spring Boot 4, Spring Modulith 2.1) with an Angular frontend and PostgreSQL.
It is also a student project: every change must be something its author can explain line by line.

## Repository layout

- `backend/` Spring Boot app (Maven), root package `app.calendula`
  - one top-level package per module: `business`, `scheduling`, `booking`, `customers`, `notifications` (`payments` later)
  - Flyway migrations in `src/main/resources/db/migration/<module>/`
- `compose.yaml` local services (PostgreSQL today; Keycloak and the app later)
- `CONTRIBUTING.md` team rules: module ownership, branches, merging, review, Definition of Done
- Planned, not there yet: `frontend/` Angular app (one lazy-loaded folder per module under `src/app/features/`), `docs/adr/` architecture decision records

## Commands

- Backend run (starts PostgreSQL from `compose.yaml` automatically, needs Docker): `cd backend && ./mvnw spring-boot:run`
- Backend build, formatting check and all tests (needs Docker for Testcontainers): `cd backend && ./mvnw verify`
- Backend format: `cd backend && ./mvnw spotless:apply`
- Planned with the frontend: `cd frontend && npm ci && npm start`, tests `npm test`, lint `npm run lint`, end to end `npx playwright test`

Run the formatter and the tests for what you changed before saying a task is done.

## Architecture rules (hard, the build enforces most of them)

- A module's public API is only its top-level package (facade service, DTOs, events). Never import from another module's sub-packages.
- Each module owns its own PostgreSQL schema. Never query another module's tables and never add cross-schema foreign keys. Refer to other modules' entities by UUID.
- Prefer domain events between modules. Use a synchronous call only when an immediate answer is needed (e.g. availability while booking). No A -> B -> C call chains.
- Events are Java records named in the past tense (`BookingConfirmed`), in the publishing module's top-level package, carrying IDs and minimal data, never JPA entities. Publish through Spring Modulith's event publication registry (outbox).
- Free slots are computed on demand from working hours minus time off minus bookings. Never add a table of slots.
- Double bookings are prevented by the PostgreSQL exclusion constraint on each staff member's time range. Do not remove or weaken it; application checks are extra, not a replacement.
- Every record has a `businessId` (multi-tenancy). Every query filters by it.
- IDs are UUIDs generated in the application.
- Times: store `Instant` / `timestamptz` in UTC, convert to the business's `ZoneId` only at the edges. Inject `Clock`; never call `Instant.now()` or `LocalDateTime.now()` directly.

## Code conventions

- Java 21: records for DTOs, events and value objects. Constructor injection only. No Lombok.
- Controllers are thin and never return JPA entities. Validate input with `@Valid`.
- Errors are RFC 9457 Problem Details from one `@RestControllerAdvice`.
- REST paths: `/api/v1/businesses/{businessId}/...`, plural nouns, JSON in camelCase, ISO-8601 times with offset, paginated lists.
- Flyway migrations: one folder per module schema, versioned by UTC timestamp (`V20261214120000__create_business.sql`), never edit a merged migration, fix forward.
- Angular: standalone components, signals, strict TypeScript, no `any` without a reason, HTTP only in services, texts through i18n (English and Polish).

## Tests

- Domain logic: plain JUnit 5 + AssertJ, no Spring context.
- Module tests: `@ApplicationModuleTest` with Testcontainers PostgreSQL. Never use H2.
- Anything time-related gets a daylight saving test (Europe/Warsaw).
- Booking changes get a concurrency test: two simultaneous bookings of one slot, exactly one succeeds.
- Frontend: Vitest for unit tests, Playwright for end-to-end tests.
- Never disable, skip or delete a failing test to make the build pass. Fix the cause or ask.

## Working style for AI assistants

- The team builds the backend first; the Angular frontend comes later, written by students who are learning Angular. On frontend tasks, explain Angular concepts as you go and prefer simple, idiomatic code over clever code.
- Keep changes small and inside one module unless asked. If a change needs another module's public API to change, stop and say so; that module's owners decide.
- Do not add new dependencies, services, message brokers or infrastructure without being asked. The project extracts services only for a concrete reason.
- Explain non-obvious code in the PR description, not in long comments. The student author must be able to explain every line.
- Commits follow Conventional Commits with the module as scope: `feat(booking): reject overlapping bookings`. English only.
- Branches are named `<type>/<issue-number>-<short-slug>`. PRs are rebased on `main` and merged with a merge commit, never squashed, so every commit must follow the format and build on its own.
- Never commit secrets, real customer data or `.env` files. Customer data is personal data under GDPR: collect the minimum and keep export and deletion working.
- Significant design decisions need an ADR in `docs/adr/`. Suggest one when a change makes such a decision.
