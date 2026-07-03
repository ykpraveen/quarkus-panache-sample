# quarkus-panache-sample

Quarkus microservices system with:
- `frontend` (Vue.js)
- `identity-service`
- `catalog-service`
- `order-service`
- `api-gateway`

Persistence model: one PostgreSQL instance with three schemas (`identity`, `catalog`, `orders`), using Panache + Hibernate ORM/JPA and Flyway migrations per schema.
Primary keys use `BIGINT` with one PostgreSQL sequence per entity table.

Build baseline: Maven + Java 21 (LTS).

## Quick Start

```bash
cp .env.example .env
docker compose up --build
```

Available at `http://localhost:8080`.

## Running Locally (JVM)

Default `docker compose up` builds JAR-based images for all backend services. Fast builds, good for iteration.

```bash
docker compose up --build
```

## Running with Native Images

Each backend service has a `Dockerfile.native` that compiles to a GraalVM native binary for sub-second startup and lower memory.

```bash
docker compose -f docker-compose.yml -f docker-compose.native.yml up --build
```

This overrides only the dockerfile path for each backend service; environment, ports, and dependencies are inherited from `docker-compose.yml`. Expect **2-6 minutes** per service on first build while the native image compiles.

## v1 Locked Decisions
- Deployment target: local Docker Compose.
- Build tool: Maven.
- Java version: 21 (LTS).
- API versioning: all routes under `/api/v1`.
- Frontend: Vue.js service named `frontend`.
- Auth target: Identity issues JWT in v1.
- Roles: `ADMIN`, `USER`.
- Public endpoints: `/api/v1/identity/register`, `/api/v1/identity/login`.
- Order statuses: `PENDING`, `CONFIRMED`, `CANCELLED`.
- Order create endpoint supports `Idempotency-Key`.
- Catalog delete behavior: soft delete via `deleted_at`.
- Pagination defaults: `limit=20`, maximum `100`.
- CORS: localhost frontend origins only.
- Observability baseline: health, metrics, correlation IDs.
- Test baseline: unit + integration per service + gateway smoke tests.
- UI component library: Vuetify.

## Important v1 Tradeoffs
1. Order creation does not synchronously validate catalog product/price in v1.
2. Identity is internal in v1; external IdP integration is planned for a later phase.
3. External IdP integration is deferred; v1 uses internally issued JWTs.

## Planned External IdP Migration
Later, replace internal token issuance with an external IdP (for example Keycloak/Auth0/Entra ID):
- Gateway and services remain JWT resource servers.
- Identity service responsibility is reduced or retired based on migration strategy.
- Client auth flows and token issuer/audience config move to the external provider.

## Local Configuration
Use `.env.example` as the source of required environment variables and create a local `.env` before running Docker Compose.
JWT validation uses `JWT_ISSUER` and `JWT_AUDIENCE` across gateway and protected services.

## Current Implementation Snapshot
- Multi-module Maven setup created for `api-gateway`, `identity-service`, `catalog-service`, `order-service`.
- Shared backend module `service-commons` centralizes common API error handling.
- Vue frontend (`frontend`) scaffolded with Vite.
- Docker Compose baseline added with one PostgreSQL instance and schema bootstrap.
- Flyway V1 migrations and Panache entities/repositories are in place.
- Identity, Catalog, and Order modules use explicit service-layer classes behind REST resources.
- API error responses are standardized for business errors as JSON payloads with `status` and `error`.
- Backend services include Quarkus observability extensions with health (`/q/health`) and Prometheus metrics (`/q/metrics`).
- Identity issues signed JWTs, and gateway/catalog/order validate JWT issuer/audience with role-based endpoint authorization.
- JWT key files are development defaults; replace them with managed secrets/keys outside local development.
- Native image support via `Dockerfile.native` files and `docker-compose.native.yml` override.
