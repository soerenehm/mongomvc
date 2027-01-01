# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Spring Boot 4.2 MVC app (Java 25, Maven, Lombok, JUnit) that renders person documents from MongoDB through Thymeleaf templates.

## Commands

Requires JDK 25 and a running Docker daemon. Use the Maven wrapper; its version is set in `.mvn/wrapper/maven-wrapper.properties`. The `Dockerfile` uses the Maven of its build image instead.

```sh
./mvnw spring-boot:run  # run on :8080, starts MongoDB via compose.yaml
./mvnw clean verify  # build, unit and integration tests
./mvnw test  # unit tests only, no Docker needed
./mvnw test -Dtest=PersonServiceTest#birthYearCoversWholeYear  # single unit test
./mvnw verify -Dit.test=PersonalControllerIT#defaultPersonIsShown  # single integration test (also runs the unit tests)
docker compose up -d --build mongomvc  # app and MongoDB in containers
docker compose --profile app down  # stop them, the data is kept
```

Integration tests are named `*IT` and run by Failsafe in `verify`; all other tests are run by Surefire in `test`.

## Architecture

Request flow: `PersonalController` → `PersonService` → `PersonRepository` (Spring Data) → Thymeleaf template.

- **Where MongoDB comes from:** locally, `spring-boot-docker-compose` starts the `mongodb` service from `compose.yaml`; in tests, `TestcontainersConfiguration` starts a throwaway container; in the app container, `SPRING_MONGODB_URI` is set by `compose.yaml`. The first two override `spring.mongodb.uri` from `application.properties`. The MongoDB version is set in both `compose.yaml` and `TestcontainersConfiguration`.
- **Compose profile:** the `mongomvc` service has the profile `app`, so that running locally starts only MongoDB.
- **Sample data:** `SampleDataInitializer` fills the database only when `persons` is empty. The integration tests rely on this data ("Ehm", born 1969).
- **Dates:** `MongoConfig` stores `LocalDate` as UTC midnight, so dates don't shift between JVM time zones.
- **Routing:** `/` shows "Ehm"; all other pages are `/{page}/{lastName}`. `/persoenlich/{lastName}` takes an optional `year`. Last name lookups ignore case.
- **Profile lists:** career, education and projects are `ProfileEntry` lists embedded in `Person`; its getters return them newest first. Documents stored before these lists existed show "Keine Einträge".
- **Templates:** head, menu and footer are in `fragments/layout.html`, the content blocks in `fragments/profil.html`; `druck.html` combines all blocks. The model attribute `currentPage` selects the highlighted menu item. Elements with the class `no-print` are hidden when printing.
- **Errors:** `PersonNotFoundException` becomes a 404 in `ExceptionControllerAdvice`. All other errors go through Spring Boot's default handling; both render `error.html`.
- **OpenAPI:** springdoc lists methods of the view controller only if they are annotated with `@Operation`.
- `Person.getAddresses()` returns an unmodifiable set; add addresses with `person.add(...)`. In templates the email is read as `person.getEMail()`, not as a property.
