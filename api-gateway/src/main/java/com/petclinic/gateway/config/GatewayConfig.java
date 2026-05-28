package com.petclinic.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("petclinic-owners", r -> r.path("/api/owners/**")
                        .uri("http://localhost:8081"))
                .route("petclinic-vets", r -> r.path("/api/vets/**")
                        .uri("http://localhost:8082"))
                .route("petclinic-visits", r -> r.path("/api/visits/**")
                        .uri("http://localhost:8083"))
                .build();
    }
}