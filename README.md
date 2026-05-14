# Spring Cloud Gateway WebFlux Prefix Proof

This repository proves the Spring Cloud Gateway Server WebFlux route prefix behavior across the latest Gateway 4 and Gateway 5 lines.

- `gateway4-proof`: Spring Boot 3.5.13, Spring Cloud 2025.0.2, Spring Cloud Gateway 4.3.4
- `gateway5-proof`: Spring Boot 4.0.3, Spring Cloud 2025.1.1, Spring Cloud Gateway 5.0.1

The proof focuses on examples currently shown in the Gateway Server WebFlux reference docs. For example, the
[Gateway Server WebFlux configuration reference](https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webflux/configuration.html)
currently shows route YAML under the old route/default-filter prefix:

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

- Gateway 4.3.4 still binds the old documentation prefix through the temporary [`GatewayServerWebfluxPropertiesMigrationListener`](https://github.com/spring-cloud/spring-cloud-gateway/blob/v4.3.4/spring-cloud-gateway-server/src/main/java/org/springframework/cloud/gateway/config/GatewayServerWebfluxPropertiesMigrationListener.java) mapping and logs a warning that the replacement is `spring.cloud.gateway.server.webflux.routes`.
- Gateway 4.3.4 binds the `server.webflux` prefix directly.
- Gateway 5.0.1 starts with the old documentation prefix, but the route is not created; `GatewayProperties.routes` is empty.
- Gateway 5.0.1 starts with the old documentation prefix, but `GET /gateway-proof` returns `404 Not Found`.
- Gateway 5.0.1 binds the `server.webflux` prefix directly, and `GET /gateway-proof` returns `200 OK` with body `routed`.
- Gateway 5.0.1 also starts with the old `spring.cloud.gateway.default-filters` prefix, but no default filters are created; `GatewayProperties.defaultFilters` is empty.
- Gateway 5.0.1 binds `spring.cloud.gateway.server.webflux.default-filters` directly.

## Gateway 4 Warning Example

Gateway 4.3.4 logs a migration warning when the old route prefix is used:

```text
Property source 'Config resource 'class path resource [old-docs-prefix.yml]' via location 'optional:classpath:/'':
    Key: spring.cloud.gateway.routes[0].id
        Line: 5
        Replacement: spring.cloud.gateway.server.webflux.routes[0].id
    Key: spring.cloud.gateway.routes[0].uri
        Line: 6
        Replacement: spring.cloud.gateway.server.webflux.routes[0].uri
    Key: spring.cloud.gateway.routes[0].predicates[0].name
        Line: 8
        Replacement: spring.cloud.gateway.server.webflux.routes[0].predicates[0].name
    Key: spring.cloud.gateway.routes[0].predicates[0].args.name
        Line: 10
        Replacement: spring.cloud.gateway.server.webflux.routes[0].predicates[0].args.name
    Key: spring.cloud.gateway.routes[0].predicates[0].args.regexp
        Line: 11
        Replacement: spring.cloud.gateway.server.webflux.routes[0].predicates[0].args.regexp

Each configuration key has been temporarily mapped to its replacement for your convenience.
To silence this warning, please update your configuration to use the new keys.
```

That warning is produced by Gateway 4's [`GatewayServerWebfluxPropertiesMigrationListener`](https://github.com/spring-cloud/spring-cloud-gateway/blob/v4.3.4/spring-cloud-gateway-server/src/main/java/org/springframework/cloud/gateway/config/GatewayServerWebfluxPropertiesMigrationListener.java). The listener looks for `spring.cloud.gateway.routes` and `spring.cloud.gateway.default-filters`, then adds replacement properties under `GatewayProperties.PREFIX`, which is `spring.cloud.gateway.server.webflux`.

Gateway 5.0.1 no longer has this migration mapping. The old-prefix test starts the app, but `GET /gateway-proof` is not routed and returns `404 Not Found`. The corrected `server.webflux` test routes the same request to an in-process `forward:/downstream` endpoint and returns `200 OK` with body `routed`.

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

To see the Gateway 5 request-level failure for the old prefix:

```bash
mvn -pl gateway5-proof -Dtest=GatewayRoutePrefixTests#oldDocumentationPrefixStartsButRequestsAreNotRouted test
```

## Why This Matters

In Gateway 4.3.4, the old docs prefix is temporarily mapped to the replacement prefix. In Gateway 5.0.1, that migration mapping is gone. A user who copies the old WebFlux route YAML from pages such as the [Gateway Server WebFlux configuration reference](https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webflux/configuration.html) into a Gateway 5 application gets a running application with no configured route.
