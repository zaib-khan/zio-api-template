# Backend template instructions

## Scope and language

- Work only inside this backend repository unless explicitly asked otherwise.
- Use English for files, directories, identifiers, routes, configuration keys,
  messages, comments, tests, and documentation.
- Read `README.md` and `documentation/architecture.md` before significant
  architecture changes.
- Prefer code as the source of truth when it differs from documentation, and
  report the discrepancy.

## Technology

- The template uses Scala 3, Java 21, sbt, ZIO, ZIO HTTP, ZIO Config, HOCON,
  Logback, and ZIO Test.
- Read exact versions from `mise.toml`, `build.sbt`, and
  `project/build.properties`.
- Do not add a database or external integration until a concrete requirement
  needs it.

## Architecture

- Organize code by feature first.
- Add `domain`, `service`, `repository`, and `http` packages progressively.
- Do not create empty layers or placeholder abstractions.
- Keep domain code independent from HTTP, persistence, configuration, and
  external integrations.
- Put use-case orchestration in `service`, repository contracts and
  implementations in `repository`, and transport concerns in `http`.
- Compose feature routes in `backend/http/AppRoutes.scala`.
- Avoid ceremonial `Port` and `Adapter` suffixes.
- Keep shared code small and justified by multiple consumers.

## Verification

Run commands from the repository root:

```bash
mise install
sbt fmt
sbt fmtCheck
sbt test
sbt startBackend
```

- Run at least `sbt test` after production-code changes.
- Add or update tests for domain rules and bug fixes.
- Report any verification that could not run.

## Logging and security

- Use `ZIO.log*`, `ZIO.logAnnotate`, and `ZIO.logSpan` in application code.
- Do not call SLF4J or Logback directly outside logging configuration code.
- Use stable event names and structured annotations.
- Never log or commit secrets, credentials, authorization headers, tokens, or
  complete sensitive payloads.
- Use environment variables for sensitive configuration and keep only safe
  examples in `.env.example`.
- Follow `documentation/logging.md` for logging conventions.
