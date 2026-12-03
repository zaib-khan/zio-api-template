---
name: add-feature
description: >-
  Add a product feature, HTTP endpoint, or persisted capability to this ZIO
  backend.
---

# Add a Feature

Implement the feature under `src/main/scala/backend/<feature>/`, creating only
the layers it needs.

## Steps

1. **Align with architecture**
   - Read `documentation/architecture.md` to confirm module boundaries and
     persistence conventions.

2. **Build the domain (`<feature>/domain/`)**
   - Define typed entity IDs extending `backend.shared.domain.ID` (e.g.
     `final case class <Feature>ID(id: UUID) extends ID`).
   - Define entities, value objects, invariants, and typed domain errors. Keep
     error enums for small focused value objects in their companion object,
     named `Error` (e.g. `GreetingName.Error`).
   - Add unit specs under `src/test/scala/backend/<feature>/domain/`.

3. **Add persistence (`<feature>/repository/`, if stateful)**
   - During pre-production (no production data), evolve the initial Flyway SQL
     schema files directly; once in production, add a new versioned migration
     `src/main/resources/db/migration/V<N>__<snake_case>.sql`.
   - Define `<Feature>Repository` returning `IO[<Feature>RepositoryError, ...]`
     (never raw `Throwable`). Give repository methods explicit domain-oriented
     names that include the entity (e.g. `findOrders`, `findOrderById`,
     `createOrder`) rather than generic names like `findById` or `insert`.
   - Define `<Feature>RepositoryError` in its own file (no `errors/` folder),
     separating mapping failures from storage failures (e.g. `AlreadyExists`,
     `MappingFailure`, `StorageFailure(cause: Throwable)`).
   - Keep JDBC-only Quill row models in `<Feature>Row.scala` (explicit units in
     column/field names when not obvious from the SQL type, no business rules or
     SQL queries) with `fromDomain`/`toDomain` returning
     `Either[<Feature>Row.Error, ...]`.
   - Implement `Postgres<Feature>Repository` using
     `backend.persistence.Database.Context` with
     `val live: URLayer[Database.Context, <Feature>Repository]`.

4. **Orchestrate use cases (`<feature>/service/`)**
   - Add one `case class` per use case under `<feature>/service/usecase/` (e.g.
     `GetOrder`, `GetOrders`, `CreateOrder`) with a `private[service]`
     constructor, `execute(request)` method, and companion-nested
     `<UseCaseName>Request` (never the `Input` suffix), `Result` (if needed),
     and `enum Error(val trace: Trace)`.
   - Expose a thin `<Feature>Service` facade
     (`val live: URLayer[..., <Feature>Service]`) that constructs and groups its
     use cases and delegates calls without duplicating business logic.
   - Read `documentation/logging.md` before adding new structured log events.
   - Add unit specs under `src/test/scala/backend/<feature>/service/`.

5. **Expose HTTP (`<feature>/http/`)**
   - Separate `<Feature>HttpError.scala` (`code`, `message` + `Schema`),
     `<Feature>RouteError.scala` (in its own file, one case per HTTP status
     wrapping `<Feature>HttpError`), and `<Feature>Response.scala` /
     `<Feature>Request.scala`.
   - Annotate `Option` fields in HTTP request and response DTOs with ZIO Schema
     `@optionalField` when the JSON field may be omitted, keeping optionality
     consistent with OpenAPI examples.
   - Define typed ZIO HTTP endpoints in `<Feature>Endpoints.scala` with explicit
     status codes, `.outErrors[<Feature>RouteError]`, `.outCodecError(...)`,
     `.tag(...)`, and `.examplesIn(...)`. Keep generated OpenAPI (`/docs`) as
     the single HTTP reference; do not duplicate endpoint docs manually in
     Markdown.
   - Decode UUID path parameters with `PathCodec.string("id")` inside the handler
     so malformed UUIDs return `400 BadRequest` instead of a route miss (`404`).
   - Implement `<Feature>Routes.scala` depending on `<Feature>Service` (never
     directly on the repository), mapping use-case errors to
     `<Feature>RouteError`, logging structured failures (`event`, `status`,
     `errorType`, `errorSource`, `logSource`, entity ID; full cause at `DEBUG`
     only), and guarding defects with `catchAllCause`.
   - Compose routes in `src/main/scala/backend/http/AppRoutes.scala`.
   - Register endpoints in `src/main/scala/backend/http/ApiDocumentation.scala`.
   - Wire new `ZLayer`s in `src/main/scala/backend/Main.scala`.
   - Add matching request files under `bruno/backend-api/`.
   - Add route specs (happy path and every error branch; use `URL.decode` for
     requests with query parameters) under `src/test/scala/backend/<feature>/http/`.

## Completion Criteria

Confirm every item before finishing:

- Every new domain rule, use case, and HTTP error mapping has a passing ZIO Test
  spec.
- Every new route is wired in `AppRoutes.scala`, registered in
  `ApiDocumentation.scala`, and present in `bruno/backend-api/`.
- `sbt fmtCheck test` exits 0.
- If a migration was added/updated and Docker/PostgreSQL is available,
  `docker compose up -d --wait` and `sbt startBackend` apply it cleanly
  (otherwise report that it could not be run).
- `documentation/architecture.md` is updated for any new module or architectural
  decision.
