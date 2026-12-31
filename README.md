## Spring Boot MVC Application

[![Build](https://github.com/soerenehm/mongomvc/actions/workflows/build.yml/badge.svg)](https://github.com/soerenehm/mongomvc/actions/workflows/build.yml)

A Thymeleaf template is filled with person documents stored in MongoDB. An empty database is filled with sample data at startup.

### Requirements

- JDK 25 (Maven is downloaded by the included wrapper `./mvnw`)
- Docker with Compose (provides MongoDB for development and for the integration tests)

### Run

| Command | Effect |
| --- | --- |
| `make run` | Runs the application locally and starts MongoDB automatically |
| `make test` | Builds the project and runs all tests |
| `./mvnw test` | Runs only the unit tests, without Docker |
| `make up` | Runs the application and MongoDB in containers |
| `make down` | Stops the containers, the data is kept |

The application is available at [http://localhost:8080](http://localhost:8080).

To use another MongoDB, set `SPRING_MONGODB_URI`. For `make run`, also set `SPRING_DOCKER_COMPOSE_ENABLED=false`.

### Endpoints

- Metrics: [http://localhost:8080/actuator](http://localhost:8080/actuator)
- OpenAPI: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Query the database

```sh-session
$ docker exec -it mongodb mongosh custom
custom> db.persons.find()
```
