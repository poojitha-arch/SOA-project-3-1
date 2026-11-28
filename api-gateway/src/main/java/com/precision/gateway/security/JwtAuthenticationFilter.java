
package com.precision.gateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path = exchange.getRequest()
                .getURI()
                .getPath();

        // 1. Skip JWT validation for authentication APIs
        if (path.equals("/api/auth") ||
                path.startsWith("/api/auth/")) {

            return chain.filter(exchange);
        }

        // 2. Get Authorization header
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        // 3. Check Bearer token
        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);

            return exchange.getResponse().setComplete();
        }

        // 4. Extract token
        String token = authHeader.substring(7);

        // 5. Validate token
        if (!jwtUtil.isTokenValid(token)) {

            exchange.getResponse()
                    .setStatusCode(HttpStatus.UNAUTHORIZED);

            return exchange.getResponse().setComplete();
        }

        // 6. Extract username and role
        String username = jwtUtil.extractUsername(token);

        String role = jwtUtil.extractRole(token);

        // 7. Forward trusted authentication headers
        var modifiedRequest = exchange.getRequest()
                .mutate()
                .headers(headers -> {
                    headers.remove("X-Auth-Username");
                    headers.remove("X-Auth-Role");
                })
                .header("X-Auth-Username", username)
                .header("X-Auth-Role", role)
                .build();

        var modifiedExchange = exchange.mutate()
                .request(modifiedRequest)
                .build();

        // 8. Forward request
        return chain.filter(modifiedExchange);
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
