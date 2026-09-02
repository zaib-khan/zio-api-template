# ZIO Backend Template

A small, production-minded starting point for building modular Scala 3 backends
with ZIO and ZIO HTTP.

## Included

- Java 21 and Scala 3 tool versions managed with `mise`;
- sbt build with Scalafmt and generated build information;
- ZIO application lifecycle and ZIO HTTP server;
- typed HOCON configuration;
- structured, human-readable console logging;
- health and greeting HTTP routes;
- feature-first modular package structure;
- ZIO Test example;
- Bruno request collection;
- project instructions and architecture documentation.

## Quick start

```bash
mise install
sbt test
sbt startBackend
```

The server listens on port `8080` by default.

```bash
curl http://localhost:8080/health
curl http://localhost:8080/greeting
```

Expected responses:

```text
Backend is running
Hello, World!
```

## Useful commands

```bash
sbt fmt
sbt fmtCheck
sbt test
sbt startBackend
sbt startBackendOnDebug
sbt startBackendOnWarn
sbt startBackendOnError
```

## Project structure

```text
src/main/scala/backend/
├── bootstrap/             # Startup presentation
├── config/                # Typed configuration
├── example/
│   ├── domain/            # Example domain model
│   └── http/              # Example feature routes
├── health/                # Health endpoint
├── http/                  # Central route composition
├── logging/               # Application lifecycle logging
└── Main.scala             # Application entry point
```

Features should add `domain`, `service`, `repository`, and `http` packages only
when those responsibilities are needed. See
[`documentation/architecture.md`](documentation/architecture.md).

## Customize the template

Before starting a new product:

1. Change `organization`, `name`, and `version` in `build.sbt`.
2. Rename the `backend` package and update `Compile / run / mainClass`.
3. Change the `backend` configuration namespace and application name.
4. Replace or remove the `example` feature and its test.
5. Rename the Bruno collection.
6. Update this README and `AGENTS.md` with product-specific instructions.

Exact versions and configuration sources are listed in
[`documentation/project-configuration.md`](documentation/project-configuration.md).
