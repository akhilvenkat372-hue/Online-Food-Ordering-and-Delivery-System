package com.wipro.gateway.filter;

import com.wipro.common.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Global gateway filter:
 *  1. Public paths (auth / /register / /login, swagger, eureka) pass through.
 *  2. All other paths require a valid Bearer token.
 *  3. On success the userId and roles are injected as request headers so
 *     downstream services can trust the identity without re-parsing the JWT.
 */
@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret:WiproCapstoneSecretKeyChangeMeInProduction0123456789}")
    private String secret;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/auth/register", "/auth/login", "/auth/public", "/swagger-ui", "/v3/api-docs"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.web.server.FilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (isPublic(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return reject(exchange, "Missing Authorization header");
        }

        try {
            Claims claims = JwtUtil.parse(authHeader.substring(7), secret);
            String userId = claims.getSubject();
            String roles = String.valueOf(claims.get("roles"));

            ServerHttpRequest mutated = exchange.getRequest().mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Email", String.valueOf(claims.get("email")))
                    .header("X-User-Roles", roles)
                    .build();

            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (JwtException ex) {
            return reject(exchange, "Invalid or expired token");
        }
    }

    private boolean isPublic(String path) {
        for (String p : PUBLIC_PATHS) {
            if (path.startsWith(p)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> reject(ServerWebExchange exchange, String reason) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"" + reason + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeAndFlushWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
