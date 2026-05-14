package com.example.gatewayproof;

import org.junit.jupiter.api.Test;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.gateway.config.GatewayProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GatewayRoutePrefixTests {

    @Test
    void oldDocumentationPrefixStartsButDoesNotCreateAnyRoutes() {
        assertRouteIds("old-docs-prefix");
    }

    @Test
    void oldDocumentationPrefixStartsButRequestsAreNotRouted() {
        try (ConfigurableApplicationContext context = gatewayContext("old-docs-prefix")) {
            String baseUrl = "http://localhost:" + context.getEnvironment().getProperty("local.server.port");

            assertThatThrownBy(() -> WebClient.create(baseUrl)
                    .get()
                    .uri("/gateway-proof")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block())
                    .isInstanceOf(WebClientResponseException.NotFound.class);
        }
    }

    @Test
    void serverWebfluxPrefixBindsRoutes() {
        assertRouteIds("server-webflux-prefix", "server_webflux_route");
    }

    @Test
    void serverWebfluxPrefixRoutesRequests() {
        try (ConfigurableApplicationContext context = gatewayContext("server-webflux-prefix")) {
            String baseUrl = "http://localhost:" + context.getEnvironment().getProperty("local.server.port");

            String body = WebClient.create(baseUrl)
                    .get()
                    .uri("/gateway-proof")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            assertThat(body).isEqualTo("routed");
        }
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
        try (ConfigurableApplicationContext context = gatewayContext(configName)) {
            GatewayProperties properties = context.getBean(GatewayProperties.class);

            assertThat(properties.getRoutes())
                    .extracting("id")
                    .containsExactly((Object[]) expectedRouteIds);
        }
    }

    private void assertDefaultFilterCount(String configName, int expectedDefaultFilters) {
        try (ConfigurableApplicationContext context = gatewayContext(configName)) {
            GatewayProperties properties = context.getBean(GatewayProperties.class);

            assertThat(properties.getDefaultFilters()).hasSize(expectedDefaultFilters);
        }
    }

    private ConfigurableApplicationContext gatewayContext(String configName) {
        return new SpringApplicationBuilder(GatewayProofApplication.class)
                .web(WebApplicationType.REACTIVE)
                .properties(
                        "spring.config.name=" + configName,
                        "server.port=0",
                        "spring.main.banner-mode=off")
                .run();
    }
}
