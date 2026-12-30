<div align="center">

# Finora-AI

**Event-driven fintech platform · Java 21 · Spring Boot 4.2.1 · Apache Kafka · MySQL**

![Active Development](https://img.shields.io/badge/status-active%20development-0F766E?style=flat-square)
![Java 21](https://img.shields.io/badge/Java-21-1E293B?style=flat-square)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring%20Boot-4.2.1-2563EB?style=flat-square)
![Apache Kafka](https://img.shields.io/badge/Kafka-user__service-D97706?style=flat-square)
![Gradle 9.9.4](https://img.shields.io/badge/Gradle-9.9.4-02303A?style=flat-square)

[Architecture](#architecture) · [Tech Stack](#tech-stack) · [REST API](#rest-api) · [Infrastructure](#infrastructure--observability) · [Structure](#structure)

</div>

---

Two independent Spring Boot microservices communicating asynchronously over Apache Kafka: **AuthService** (`:9898`) owns credentials, JWTs, and refresh tokens; **UserService** (`:9810`) consumes registration events and manages user profiles in its own MySQL schema.

![Current architecture](docs/architecture/current-system.svg)

## Status

Active development — **not production-ready**. Use synthetic data in isolated environments only.

| State | Details |
| --- | --- |
| **Implemented** | Signup, login, HS256 JWT (`100 min`), refresh UUIDs (`100 min`), `/auth/v1/ping`, Kafka profile sync, profile APIs, health checks, Dockerfiles, Compose |
| **Partial** | Role model & `@EnableMethodSecurity` present (not enforced); Actuator & Micrometer in AuthService (no Prometheus exporter yet) |
| **External** | AWS Lightsail (Ubuntu), SSH tunnels, MySQL, Kafka, Prometheus & Grafana configured outside this repo |
| **Planned** | API gateway, notifications, templates, billing, ledger, reporting, AI analytics |

## Architecture

### AuthService Internal Design
Request flow across `JwtAuthFilter`, `controller/SecurityConfig`, `AuthController`, `TokenController`, `service/`, MySQL, and `UserInfoProducer`.

![AuthService internal design](docs/architecture/authservice-design.svg)

### Registration Flow
Persists credentials, publishes a 5-field `UserInfoEvent` to `user_service`, creates a refresh UUID, and returns `{ accessToken, token, userId }`.

![Registration flow](docs/architecture/registration.svg)

### Token Lifecycle
Stateless `HS256` JWTs (`JWT_EXPIRATION_MS`, default `6000000 ms` / `100 min`) paired with DB-backed refresh UUIDs (`100 min`). Renewal returns the same UUID and deletes expired rows on check.

![Token lifecycle](docs/architecture/token-lifecycle.svg)

### Kafka Event Contract
`UserInfoSerializer` emits `UserInfoEvent` JSON (`user_id`, `first_name`, `last_name`, `email`, `phone_number`) to `user_service` — credentials and roles stay inside AuthService.

![Kafka event contract](docs/architecture/kafka-contract.svg)

### Database Design
Both services name their table `users` — **keep schemas separate**. `user_id` syncs logically via Kafka with no cross-schema foreign key.

![Database ER diagram](docs/architecture/data-model.svg)

### Target Platform
Solid boxes exist on `main`; dashed boxes represent the broader platform vision.

![Target platform](docs/architecture/target-platform.svg)

## Infrastructure & Observability

### Deployment Topology
Both services are configured strictly via environment variables (`MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DB`, `MYSQL_USER`, `MYSQL_PASSWORD`, `KAFKA_HOST`, `KAFKA_PORT`, `JWT_SECRET`) with Dockerfiles and `services.yml` at the repo root.

![Infrastructure and deployment topology](docs/architecture/lightsail-network.svg)

### Monitoring
AuthService exposes `/health` and `/actuator/health` with Micrometer Core `1.18.1`; UserService exposes `/health`. Prometheus scraping and Grafana dashboards are planned.

![Monitoring and observability](docs/architecture/observability.svg)

## Tech Stack

Aligned across both services: **Java `21`** · **Gradle `9.9.4`** · **Spring Boot `4.2.1`** · **Spring Framework `7.1.1`** · **Lombok `1.18.48`** · **JUnit Jupiter `6.1.3`**.

| Layer | AuthService | UserService |
| --- | --- | --- |
| Persistence | JPA `4.2.1` · Hibernate `7.4.18.Final` · HikariCP `7.1.0` · MySQL `26.10.0` | JPA `4.2.1` · Hibernate `7.4.18.Final` · HikariCP `7.1.0` · MySQL `26.10.0` |
| Messaging / JSON | Spring Kafka `4.2.1` (`4.4.0`) · Jackson `2.21.9` / `3.1.9` | Spring Kafka `4.2.1` (`4.4.0`) · Jackson `2.21.9` / `3.1.9` |
| Security / Cloud | Spring Security `7.2.1` · JJWT `0.12.5` · Spring Cloud `2025.1.4` | — |
| Health / Tests | `/health` · Actuator · Micrometer `1.18.1` · JUnit Jupiter `6.1.3` | `/health` · JUnit Jupiter `6.1.3` |

## REST API

JSON over `Content-Type: application/json`, case-sensitive paths.

| Service | Method | Path | Auth | Success / Errors |
| --- | --- | --- | --- | --- |
| Auth | `POST` | `/auth/v1/signup` | Public | `200` `{ accessToken, token, userId }` · `400` exists · `500` error |
| Auth | `POST` | `/auth/v1/login` | Public | `200` `{ accessToken, token }` · `401` invalid credentials |
| Auth | `POST` | `/auth/v1/refreshToken` | Refresh UUID | `200` new JWT + same UUID · throws if invalid/expired |
| Auth | `GET` | `/auth/v1/ping` | Bearer JWT | `200` `userId` · `401` unauthorized |
| Auth | `GET` | `/health` · `/actuator/health` | Public | `200` `true` / health JSON (`/actuator` requires JWT) |
| User | `GET` | `/user/v1/getUser` | None | `200` profile (expects JSON body) · `404` missing |
| User | `POST` | `/user/v1/createUpdate` | None | `200` full-row upsert · `404` on error |
| User | `GET` | `/health` | None | `200` `true` |

## Structure

```text
Finora-AI/
├── authservice/           Boot 4.2.1 (:app), Dockerfile, cloudformation-template.yaml, .github/workflows/deploy.yml
│   └── app/src/main/java/dev/finora_ai/authservice/
│                          auth, controller (incl. SecurityConfig), entities, eventProducer, model,
│                          repository, request, response, serializer, service, utils
├── userservice/           Boot 4.2.1, Dockerfile
│   └── src/main/java/dev/finora_ai/userservice/
│                          config, consumer (listener + controller), deserializer, entities, repository, service
├── docs/architecture/     9 SVG diagrams + editable Excalidraw sources/
└── services.yml           Docker Compose stack (ZooKeeper, Kafka, MySQL, both services, optional Kong)
```

---

**Contributing:** Open an issue or branch from `main`, keep PRs scoped, and never commit secrets or IPs.  

**Author:** [Aditya Saraswat](https://github.com/adityasx69)
