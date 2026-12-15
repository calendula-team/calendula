# Calendula

Open-source appointment booking for small service businesses: hair salons, physiotherapists,
tutors and similar. No commission, self-hostable.

Calendula is a Spring Modulith modular monolith (Java 21, Spring Boot 4, Spring Modulith 2.1)
with PostgreSQL, and an Angular frontend to come. It is built as a Mate academy student project,
where each student owns a module.

## Prerequisites

- JDK 21 or newer
- Docker (local PostgreSQL and the Testcontainers tests use it)

Maven does not need to be installed: use the wrapper `./mvnw` (`mvnw.cmd` on Windows).

## Run the backend

```sh
cd backend
./mvnw spring-boot:run
```

Spring Boot starts PostgreSQL from `compose.yaml` and Flyway creates the schema.
Check it with `curl localhost:8080/actuator/health`.

## Test and format

```sh
cd backend
./mvnw verify          # formatting check, unit, module-boundary and Testcontainers tests
./mvnw spotless:apply  # format the code (google-java-format)
```

## Project layout

- `backend/` Spring Boot app. Each direct sub-package of `app.calendula` is a module;
  `ModularityTests` fails the build when a module uses another module's internals.
- `backend/src/main/resources/db/migration/<module>/` Flyway migrations, one folder per module.
- `compose.yaml` local services.
- `CLAUDE.md` conventions for people and AI assistants.

## License

Calendula is free software under the [GNU Affero General Public License v3.0](LICENSE)
(AGPL-3.0-only). You may use, change and share it, including commercially. If you run a
modified version as a network service, you must offer its source code to the users of that
service.

Contributions are accepted under the [Contributor License Agreement](CLA.md); see
[CONTRIBUTING.md](CONTRIBUTING.md#license-and-contributor-license-agreement).
