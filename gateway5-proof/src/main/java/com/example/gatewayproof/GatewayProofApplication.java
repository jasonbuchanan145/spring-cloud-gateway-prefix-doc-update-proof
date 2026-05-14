package com.example.gatewayproof;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@SpringBootApplication
public class GatewayProofApplication {

    @Bean
    RouterFunction<ServerResponse> downstreamRoutes() {
        return route(GET("/downstream"), request -> ServerResponse.ok().bodyValue("routed"));
    }
}
