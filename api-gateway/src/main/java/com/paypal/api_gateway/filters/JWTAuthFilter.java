package com.paypal.api_gateway.filters;

import com.paypal.api_gateway.util.JWTUtil;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;


@Component
public class JWTAuthFilter implements GlobalFilter, Ordered {

    private static final List<String> PUBLIC_PATHS = List.of(
            "/auth/signup",
            "/auth/login"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
        String path = exchange.getRequest().getPath().value();
        String normalizedPath = path.replaceAll("/+$", "");

        if(PUBLIC_PATHS.contains(normalizedPath)){
            return chain.filter(exchange)
                    .doOnSubscribe(s -> System.out.println("Proceeding without check"))
                    .doOnSuccess(v -> System.out.println("successfully passed"))
                    .doOnError(e -> System.err.println("error occured"));
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if(authHeader==null ||!authHeader.startsWith("Bearer ")){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            System.out.println("Provide a bearer token");
            return exchange.getResponse().setComplete();
        }

        try{
            String token = authHeader.substring(7);
            Claims claims = JWTUtil.validateToken(token);

            // extract required claims; avoid ClassCast issues
            String userEmail = claims.getSubject();
            String userId = String.valueOf(claims.get("userId"));
            String userRole = claims.get("role", String.class);

            var mutatedRequest = exchange.getRequest().mutate()
                    .header("X-User-Email", userEmail)
                    .header("X-User-Id", userId)
                    .header("X-User-Role", userRole)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build())
                    .doOnSubscribe(s -> System.out.println("Proceeding without check"))
                    .doOnSuccess(v -> System.out.println("successfully passed"))
                    .doOnError(e -> System.err.println("error occured"));

        }catch (Exception e){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            System.out.println("error");
            return exchange.getResponse().setComplete();
        }

    }

    @Override
    public int getOrder() {
        return -100;
    }
}