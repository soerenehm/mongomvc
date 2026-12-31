.PHONY: run test up down

# Local application, MongoDB is started automatically
run:
	./mvnw spring-boot:run

test:
	./mvnw clean verify

# Application and MongoDB in containers
up:
	docker compose --profile app up -d --build

down:
	docker compose --profile app down
