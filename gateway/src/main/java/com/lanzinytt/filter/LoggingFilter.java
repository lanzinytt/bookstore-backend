package com.lanzinytt.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("Request Path: {} Method: {}", exchange.getRequest().getPath(), exchange.getRequest().getMethod());
        
        return chain.filter(exchange)
            .doOnError(ex -> {
                log.error("Error in gateway filter chain", ex);
                log.error("Error type: {}", ex.getClass().getName());
                log.error("Error message: {}", ex.getMessage());
            })
            .doFinally(signal -> {
                log.info("Response Status: {}", exchange.getResponse().getStatusCode());
            });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
