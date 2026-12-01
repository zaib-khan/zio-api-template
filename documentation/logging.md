# Structured logging

## Overview

Application code logs through ZIO. Records flow through SLF4J 2 and Logback to
standard output:

```text
ZIO.log* -> zio-logging -> SLF4J 2 -> Logback -> console
```

Console output is configured in `src/main/resources/logback.xml`.

## Application logging rules

Use the appropriate ZIO level and attach searchable context as annotations:

```scala
ZIO.logAnnotate("event", "example.completed") {
  ZIO.logAnnotate("exampleId", exampleId) {
    ZIO.logInfo("Example completed")
  }
}
```

Messages and stable event names should be in English. Never log passwords,
tokens, authorization headers, credentials, complete sensitive payloads, or
unnecessary personal information.

## Lifecycle events

| Event | Level | Meaning |
| --- | --- | --- |
| `application.configuration.failed` | `ERROR` | Configuration could not be loaded; the reason identifies the affected section. |
| `application.started` | `INFO` | The HTTP server is listening. |
| `application.startup.failed` | `ERROR` | Startup failed with a concise reason. |

The complete startup failure cause is emitted at `DEBUG` only.

## Log levels

`INFO` is the default. Use the dedicated sbt tasks locally:

```bash
sbt startBackend
sbt startBackendOnDebug
sbt startBackendOnWarn
sbt startBackendOnError
```

Alternatively:

```bash
BACKEND_LOG_LEVEL=DEBUG sbt run
```

The console highlights timestamps, levels, logger names, annotation keys, and
annotation values with restrained ANSI colors.

## Production evolution

If a deployment platform later requires JSON logs, add a production Logback
configuration. Application logging calls should not need to change.
