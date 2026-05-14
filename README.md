# Spring Cloud Gateway WebFlux Prefix Proof

This repository proves the Spring Cloud Gateway Server WebFlux route prefix behavior across the latest Gateway 4 and Gateway 5 lines.

- `gateway4-proof`: Spring Boot 3.5.13, Spring Cloud 2025.0.2, Spring Cloud Gateway 4.3.4
- `gateway5-proof`: Spring Boot 4.0.3, Spring Cloud 2025.1.1, Spring Cloud Gateway 5.0.1

The proof focuses on examples currently shown in the Gateway Server WebFlux reference docs. Those examples use the old route/default-filter prefix:

```yaml
spring:
  cloud:
    gateway:
      routes:
```

Gateway Server WebFlux now binds route configuration under:

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
```

## What The Tests Prove

- Gateway 4.3.4 still binds the old documentation prefix through a temporary migration mapping and logs a warning that the replacement is `spring.cloud.gateway.server.webflux.routes`.
- Gateway 4.3.4 binds the `server.webflux` prefix directly.
- Gateway 5.0.1 starts with the old documentation prefix, but the route is not created; `GatewayProperties.routes` is empty.
- Gateway 5.0.1 binds the `server.webflux` prefix directly.
- Gateway 5.0.1 also starts with the old `spring.cloud.gateway.default-filters` prefix, but no default filters are created; `GatewayProperties.defaultFilters` is empty.
- Gateway 5.0.1 binds `spring.cloud.gateway.server.webflux.default-filters` directly.

## Run Locally

```bash
mvn test
```

To see the Gateway 4 migration warning for the old prefix:

```bash
mvn -pl gateway4-proof -Dtest=GatewayRoutePrefixTests#oldDocumentationPrefixStillBindsRoutesThroughMigrationMapping test
```

To see the Gateway 5 behavior where the application starts but the old route is not bound:

```bash
mvn -pl gateway5-proof -Dtest=GatewayRoutePrefixTests#oldDocumentationPrefixStartsButDoesNotCreateAnyRoutes test
```

## Why This Matters

In Gateway 4.3.4, the old docs prefix is temporarily mapped to the replacement prefix. In Gateway 5.0.1, that migration mapping is gone. A user who copies the old WebFlux route YAML into a Gateway 5 application gets a running application with no configured route.
