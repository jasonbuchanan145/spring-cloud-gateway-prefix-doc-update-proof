package com.example.gatewayproof;

import org.junit.jupiter.api.Test;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.gateway.config.GatewayProperties;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class GatewayRoutePrefixTests {

    @Test
    void oldDocumentationPrefixStillBindsRoutesThroughMigrationMapping() {
        assertRouteCount("old-docs-prefix", 1);
    }

    @Test
    void serverWebfluxPrefixBindsRoutes() {
        assertRouteCount("server-webflux-prefix", 1);
    }

    private void assertRouteCount(String configName, int expectedRoutes) {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(GatewayProofApplication.class)
                .web(WebApplicationType.REACTIVE)
                .properties(
                        "spring.config.name=" + configName,
                        "server.port=0",
                        "spring.main.banner-mode=off")
                .run()) {
            GatewayProperties properties = context.getBean(GatewayProperties.class);

            assertThat(properties.getRoutes()).hasSize(expectedRoutes);
        }
    }
}
