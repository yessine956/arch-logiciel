package com.shopsmart.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("produits", r -> r.path("/api/produits", "/api/produits/**")
                        .uri("http://localhost:8081"))
                .route("commandes", r -> r.path("/api/commandes", "/api/commandes/**")
                        .uri("http://localhost:8082"))
                .build();
    }
}
