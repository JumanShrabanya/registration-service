# Registration Service

Manages participant registrations for events in the University Event Management Platform.

## Tech Stack

- Java 21, Spring Boot 4.1
- Spring Security + JWT (HS256, `nimbus-jose-jwt`)
- Spring Data JPA + PostgreSQL + Flyway
- Spring Cloud OpenFeign (calls Event Service)
- UUID primary keys

## Requirements

- JDK 21
- PostgreSQL
- Auth Service issuing JWTs (shared `JWT_SECRET`)

## Configuration

Environment variables:

| Variable | Description |
|---|---|
| `database_url` | PostgreSQL JDBC URL |
| `database_username` | DB user |
| `database_password` | DB password |
| `JWT_SECRET` | HMAC secret shared with Auth Service (min 32 chars) |
| `EVENT_SERVICE_URL` | Event Service base URL (default `http://localhost:8081`) |

## Run

```bash
mvnw spring-boot:run
```

Server runs on port `8082`. Flyway applies `src/main/resources/db/migration`.

## JWT

The Registration Service validates JWTs locally (signature + expiry). Expected claims from Auth Service:

```json
{
  "sub": "U123",
  "roles": ["PARTICIPANT"],
  "collegeId": "C456",
  "participantId": "P123"
}
```

`participantId` is taken from the token, never from the client.

## API

All endpoints require `Authorization: Bearer <jwt>` and the `PARTICIPANT` role.

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/registrations` | Create registration (`{"eventId": "..."}`) |
| GET | `/api/v1/registrations/{registrationId}` | Get one registration |
| GET | `/api/v1/registrations/me` | List own registrations |
| GET | `/api/v1/registrations/event/{eventId}` | Get registration for an event |
| PATCH | `/api/v1/registrations/{registrationId}/cancel` | Cancel a registration |

Before creating a registration the service calls `GET /events/{eventId}/registration-info` on the Event Service (via Feign) to check the event is PUBLISHED, registration is open, and capacity is available.

## Project Structure

```text
controller/   REST endpoints
service/      business logic
repository/   Spring Data JPA
model/        JPA entity + enums
dto/          request/response/client DTOs
client/       Feign client for Event Service
config/       security + web config
security/     JWT filter, validator, handlers
exception/    custom exceptions + global handler
```
