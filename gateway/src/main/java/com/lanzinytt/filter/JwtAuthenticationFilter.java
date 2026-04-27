package com.lanzinytt.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.lanzinytt.constant.JwtClaimsConstant;
import com.lanzinytt.properties.JwtProperties;
import com.lanzinytt.util.JwtUtil;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtProperties jwtProperties;

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String[] EXCLUDED_PATHS = {
        "/account/auth", 
        "/account/userRegister",
        "/account/adminRegister",
        "/swagger-ui",
        "/v3/api-docs"
    };

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        if (isExcludedPath(path)) {
            log.info("路径 {} 不需要认证，放行", path);
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String token = null;

        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            token = authHeader.substring(BEARER_PREFIX.length());
        } else {
            String signTokenName = jwtProperties.getSignTokenName();
            if (signTokenName != null && !signTokenName.isEmpty()) {
                String headerToken = request.getHeaders().getFirst(signTokenName);
                if (headerToken != null) {
                    token = headerToken;
                }
            }
        }

        if (token == null) {
            log.warn("缺少认证 token，路径: {}", path);
            return sendErrorResponse(exchange, HttpStatus.UNAUTHORIZED, "缺少认证信息");
        }

        try {
            Claims claims = JwtUtil.parseJWT(jwtProperties.getSignSecretKey(), token);
            
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.ID).toString());
            Integer role = Integer.valueOf(claims.get(JwtClaimsConstant.ROLE).toString());

            log.info("token验证成功, 用户ID: {}, 角色: {}", userId, role);

            ServerHttpRequest newRequest = request.mutate()
                    .header("X-User-Id", userId.toString())
                    .header("X-User-Role", role.toString())
                    .build();

            ServerWebExchange newExchange = exchange.mutate().request(newRequest).build();
            return chain.filter(newExchange);

        } catch (Exception e) {
            log.error("Token验证失败: {}", e.getMessage());
            return sendErrorResponse(exchange, HttpStatus.UNAUTHORIZED, "Token验证失败");
        }
    }

    private boolean isExcludedPath(String path) {
        for (String excludedPath : EXCLUDED_PATHS) {
            if (path.contains(excludedPath)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> sendErrorResponse(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        
        String body = String.format("{\"code\": %d, \"message\": \"%s\"}", status.value(), message);
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -2;
    }
}
