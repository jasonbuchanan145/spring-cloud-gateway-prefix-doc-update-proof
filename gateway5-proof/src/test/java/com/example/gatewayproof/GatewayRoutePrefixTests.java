package com.example.gatewayproof;

import org.junit.jupiter.api.Test;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.gateway.config.GatewayProperties;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class GatewayRoutePrefixTests {

    @Test
    void oldDocumentationPrefixStartsButDoesNotCreateAnyRoutes() {
        assertRouteIds("old-docs-prefix");
    }

    @Test
    void serverWebfluxPrefixBindsRoutes() {
        assertRouteIds("server-webflux-prefix", "server_webflux_route");
    }

    @Test
    void oldDocumentationPrefixStartsButDoesNotCreateDefaultFilters() {
        assertDefaultFilterCount("old-default-filters-prefix", 0);
    }

    @Test
    void serverWebfluxPrefixBindsDefaultFilters() {
        assertDefaultFilterCount("server-webflux-default-filters-prefix", 1);
    }

    private void assertRouteIds(String configName, String... expectedRouteIds) {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(GatewayProofApplication.class)
                .web(WebApplicationType.REACTIVE)
                .properties(
                        "spring.config.name=" + configName,
                        "server.port=0",
                        "spring.main.banner-mode=off")
                .run()) {
            GatewayProperties properties = context.getBean(GatewayProperties.class);

            assertThat(properties.getRoutes())
                    .extracting("id")
                    .containsExactly((Object[]) expectedRouteIds);
        }
    }

    private void assertDefaultFilterCount(String configName, int expectedDefaultFilters) {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(GatewayProofApplication.class)
                .web(WebApplicationType.REACTIVE)
                .properties(
                        "spring.config.name=" + configName,
                        "server.port=0",
                        "spring.main.banner-mode=off")
                .run()) {
            GatewayProperties properties = context.getBean(GatewayProperties.class);

            assertThat(properties.getDefaultFilters()).hasSize(expectedDefaultFilters);
        }
    }
}
