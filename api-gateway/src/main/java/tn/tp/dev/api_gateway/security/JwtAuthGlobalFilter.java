package tn.tp.dev.api_gateway.security;

import java.nio.charset.StandardCharsets;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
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

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    static final String USER_HEADER = "X-User-Name";
    static final String ROLE_HEADER = "X-User-Role";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtValidator jwtValidator;
    private final AccessRules accessRules;

    public JwtAuthGlobalFilter(JwtValidator jwtValidator, AccessRules accessRules) {
        this.jwtValidator = jwtValidator;
        this.accessRules = accessRules;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (accessRules.isPublic(request.getMethod(), request.getPath().pathWithinApplication())) {
            return chain.filter(exchange.mutate().request(withoutIdentityHeaders(request).build()).build());
        }

        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Missing bearer token");
        }
        return jwtValidator.validate(authorization.substring(BEARER_PREFIX.length()))
                .map(user -> authorize(exchange, chain, user))
                .orElseGet(() -> reject(exchange, HttpStatus.UNAUTHORIZED, "Invalid or expired token"));
    }

    private Mono<Void> authorize(ServerWebExchange exchange, GatewayFilterChain chain, AuthenticatedUser user) {
        ServerHttpRequest request = exchange.getRequest();
        boolean allowed = accessRules.requiredRoles(request.getMethod(), request.getPath().pathWithinApplication())
                .map(roles -> roles.contains(user.role()))
                .orElse(true);
        if (!allowed) {
            return reject(exchange, HttpStatus.FORBIDDEN, "Role " + user.role() + " is not allowed here");
        }
        ServerHttpRequest authenticated = withoutIdentityHeaders(request)
                .header(USER_HEADER, user.username())
                .header(ROLE_HEADER, user.role())
                .build();
        return chain.filter(exchange.mutate().request(authenticated).build());
    }

    // Clients must never be able to forge the identity headers the downstream services trust.
    private ServerHttpRequest.Builder withoutIdentityHeaders(ServerHttpRequest request) {
        return request.mutate().headers(headers -> {
            headers.remove(USER_HEADER);
            headers.remove(ROLE_HEADER);
        });
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer body = response.bufferFactory()
                .wrap(("{\"error\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(body));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
