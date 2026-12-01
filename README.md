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
curl -X POST http://localhost:8080/greetings -H "Content-Type: application/json" -d '{"name":"Zaib"}'
```

Expected responses:

```text
Backend is running
Hello, World!
{"message":"Bonjour Zaib !"}
```

A blank name returns HTTP 400 with `{"code":"invalid_name","message":"Name must not be empty"}`.
The generated API documentation is available at `http://localhost:8080/docs`.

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

## Local environment

The `startBackend` tasks read an optional `.env` file in the project root on
each launch. Copy `.env.example` to `.env` to set local defaults. Environment
variables already present in the sbt process take precedence over `.env`;
`startBackendOnDebug`, `startBackendOnWarn`, and `startBackendOnError` explicitly
set their respective log level above both sources. The ordinary `startBackend`
uses the configured level, or INFO when none is set. `sbt run` does not load
`.env`.

The file accepts one `KEY=VALUE` assignment per line, optionally prefixed by
`export `. Blank lines and lines beginning with `#` are ignored. Whitespace
around keys and values is trimmed; matching surrounding single or double quotes
are removed. Values can contain `=`. Shell expansion, escape processing, and
inline comments are not supported. Lines without `=` or with an empty key are
ignored; the last assignment for a repeated key wins.

## Project structure

```text
src/main/scala/backend/
├── bootstrap/             # Startup presentation
├── config/                # Typed configuration
├── example/
│   ├── domain/            # Example domain model
│   ├── service/ # Greeting use case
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
