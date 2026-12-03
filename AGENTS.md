# ZIO Backend Template

## Conventions

- Write all code, identifiers, routes, config keys, log events, comments, tests,
  commit messages, and documentation in English.
- Treat code as the source of truth when documentation differs, and report the
  discrepancy.
- **Scala 3 & ZIO style**:
  - Use braces `{}` for Scala block bodies spanning more than 3 lines
    (indentation syntax is allowed up to 3 body lines; apply to new and modified
    code without reformatting unrelated code).
  - Place imports at the top of Scala files by default; use local imports only
    for a concrete narrower scope (e.g. `import ctx.*` inside a repository).
  - Use companion `apply` for pure construction (`ZLayer.fromFunction`), `make`
    for effectful ZIO construction (`ZLayer.fromZIO`), and `ZLayer.scoped` for
    scoped resource acquisition.
- **Git commits**: use `type(scope): message` in imperative English with a
  required scope (e.g. `feat(greeting): add greeting creation endpoint`). Allowed
  types: `feat`, `fix`, `refactor`, `docs`, `style`, `test`, `perf`, `ci`,
  `build` (preferred over `chore` for dependency/build updates), `chore`,
  `revert`.

## Guardrails

- **Feature-first, pure domain**: place product code under
  `src/main/scala/backend/<feature>/`, add only layers that carry real logic,
  keep `domain` free of HTTP/JDBC/config/external dependencies, and omit
  `Port`/`Adapter` suffixes.
- **Migrations**: during pre-production development (no production users or
  production data), evolve the initial Flyway SQL schema files directly. Once
  in production, leave applied migrations untouched and put every schema change
  in a new versioned file (`src/main/resources/db/migration/V<N>__*.sql`).
- **Minimal dependencies**: add sbt dependencies or external integrations only
  for a concrete requirement.
- **Structured logging**: log through `ZIO.log*`, `ZIO.logAnnotate`, and
  `ZIO.logSpan`; keep SLF4J/Logback calls inside `backend/logging/`.
- **Secrets**: supply credentials and tokens via env vars, keep only safe local
  defaults in `.env.example`, and exclude secrets, auth headers, and sensitive
  payloads from logs and git.

## Verification & Done

Run with Java 21 (`mise`): `sbt fmtCheck test` (run `sbt fmt` to fix formatting).

A code change is done when:

1. `sbt fmtCheck test` exits 0 (explicitly report any check that could not run,
   e.g. PostgreSQL/Docker unavailable).
2. Every new or changed domain rule, HTTP contract, and bug fix has a passing
   ZIO Test spec.
3. `documentation/architecture.md` reflects any structural or domain-modeling
   decision made.

## References

- `documentation/architecture.md` — read for architecture, schema, or
  cross-feature changes.
- `documentation/logging.md` — read when adding or changing structured log
  events.
- `documentation/project-configuration.md` — read for exact tool versions and
  configuration sources.
- `README.md` — read for local PostgreSQL startup or `.env` loading.
