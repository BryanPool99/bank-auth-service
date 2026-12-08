# Bank Auth Service

Reactive Spring Boot microservice that authenticates users and issues signed JWTs with role-based access
control. It follows the same hexagonal layout as the other bank services: domain, application ports/use
cases, and REST/MongoDB/Kafka adapters. RxJava 3 is used for the reactive flows.

## Stack

- Java 17
- Spring Boot 4.0.10, Spring Cloud 2025.1.5
- WebFlux + Spring Security (OAuth2 Resource Server, JWT)
- Reactive MongoDB, Reactive Redis (catalogs cache), Spring Kafka
- Spring Data MongoDB, OpenAPI Generator, JaCoCo, Checkstyle, Lombok

## Endpoints (`/api/v1`)

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/auth/login` | public | Authenticate and obtain a JWT |
| GET | `/auth/me` | authenticated | Current authenticated user |
| POST | `/users` | ADMIN | Create a user |
| GET | `/users` | ADMIN | List users |
| GET | `/users/{id}` | ADMIN | Get a user |
| PATCH | `/users/{id}` | ADMIN | Partially update a user |
| DELETE | `/users/{id}` | ADMIN | Delete a user |
| GET | `/catalogs/roles` | authenticated | Cached role catalog (Redis) |

Roles: `ADMIN`, `SELLER`, `CLIENT`. The default administrator (`admin` / `admin123`) is seeded on first
start and is only used for local development.

## Events

On user creation the service publishes `bank.auth.user-created` (Avro-free JSON payload) keyed by user id.
Other services consume it to keep local projections.

## Run and test

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Configuration defaults point to the Docker infrastructure (`localhost:27017` MongoDB replica set,
`localhost:9092` Kafka, `localhost:6379` Redis). The Config Server (`bank-config-repo`) can override them.
