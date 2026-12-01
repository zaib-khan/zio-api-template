# Backend architecture

## Overview

This template uses a feature-first modular architecture. Each feature owns its
code and gains architectural layers only when they serve a concrete need.

```text
src/main/scala/backend/
├── example/
│   ├── domain/Greeting.scala
│   ├── service/
│   └── http/GreetingRoutes.scala
├── health/HealthRoutes.scala
├── http/AppRoutes.scala
├── config/
├── logging/
├── bootstrap/
└── Main.scala
```

The target shape of a mature feature is:

```text
feature/
├── domain/
├── service/
├── repository/
└── http/
```

Empty packages are not created in advance.

## Responsibilities

### Domain

Entities, value objects, validation rules, and typed domain errors. Domain code
must not depend on HTTP, databases, configuration files, or external services.

### Service

Use-case orchestration and business workflows. Services may coordinate domain
rules and repositories, but do not parse HTTP requests or contain
database-specific code.

### Repository

Repository contracts and concrete implementations. Begin with the simplest
implementation that meets the current requirement and introduce persistence
without changing domain rules.

### HTTP

Routes, request and response DTOs, serialization, and error translation. Each
feature owns its routes. `backend/http/AppRoutes.scala` only composes routes and
shared HTTP middleware.

## Dependency direction

```text
HTTP -> Service -> Domain
          |
          v
      Repository
```

Infrastructure details depend on domain concepts, never the reverse.

## Example feature

The `example` package demonstrates a domain rule, a service and use case,
and typed HTTP endpoints. The stateless greeting requires no repository.
Replace or remove this feature when creating a real product.

## Evolution strategy

1. Define and test the feature domain.
2. Add a service when orchestration is needed.
3. Add a repository when state must be accessed or persisted.
4. Add HTTP DTOs and routes at the application boundary.
5. Introduce external infrastructure behind feature-owned contracts.
