## Spring Boot MVC Application

[![Build](https://github.com/soerenehm/mongomvc/actions/workflows/build.yml/badge.svg)](https://github.com/soerenehm/mongomvc/actions/workflows/build.yml)

A Thymeleaf template is filled with person documents stored in MongoDB. An empty database is filled with sample data at startup.

### Requirements

- JDK 25 (Maven is downloaded by the included wrapper `./mvnw`)
- Docker with Compose (provides MongoDB for development and for the integration tests)

### Run

Run the application locally, MongoDB is started and stopped automatically:

```sh
./mvnw spring-boot:run
```

Run the application and MongoDB in containers, and stop them again (the data is kept):

```sh
docker compose up -d --build mongomvc
docker compose --profile app down
```

The application is available at [http://localhost:8080](http://localhost:8080).

To use another MongoDB, set `SPRING_MONGODB_URI`. For a local run, also set `SPRING_DOCKER_COMPOSE_ENABLED=false`.

### Test

```sh
./mvnw test          # unit tests, without Docker
./mvnw clean verify  # build, unit and integration tests
```

### Endpoints

- Pages: `/` and `/persoenlich`, `/beruf`, `/ausbildung`, `/projekte`, `/druck`, each followed by `/{lastName}`
- Filter by birth year: [http://localhost:8080/persoenlich/Ehm?year=1969](http://localhost:8080/persoenlich/Ehm?year=1969)
- Metrics: [http://localhost:8080/actuator](http://localhost:8080/actuator)
- OpenAPI: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Query the database

```sh-session
$ docker exec -it mongodb mongosh custom
custom> db.persons.find()
```
