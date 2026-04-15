package com.lanzinytt.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class GatewayRouteConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        log.info("Loading gateway routes via Java config...");
        return builder.routes()
                .route("product-route", r -> r
                        .path("/api/product/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("http://product-service.bookstore.svc.cluster.local:8082"))
                .route("user-route", r -> r
                        .path("/api/user/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("http://user-service.bookstore.svc.cluster.local:8081"))
                .route("order-route", r -> r
                        .path("/api/order/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("http://order-service.bookstore.svc.cluster.local:8083"))
                .build();
    }
}
