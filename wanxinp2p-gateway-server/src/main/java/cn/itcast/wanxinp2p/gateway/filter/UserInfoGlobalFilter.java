package cn.itcast.wanxinp2p.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关验签后，把 JWT 里的用户信息解析出来，写入请求头透传给下游服务。
 * <p>
 * 下游服务可通过 {@code @RequestHeader("X-User-Mobile")} / {@code @RequestHeader("X-User-Username")}
 * 直接拿到「当前登录用户是谁」，无需自己再验签。
 */
@Component
public class UserInfoGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                // 只处理已通过 JWT 验签的请求，匿名请求直接跳过
                .filter(auth -> auth instanceof JwtAuthenticationToken)
                .map(auth -> {
                    Jwt jwt = ((JwtAuthenticationToken) auth).getToken();
                    String mobile = jwt.getClaimAsString("mobile");
                    String username = jwt.getSubject();

                    ServerHttpRequest request = exchange.getRequest().mutate()
                            .header("X-User-Mobile", mobile == null ? "" : mobile)
                            .header("X-User-Username", username == null ? "" : username)
                            .build();
                    return exchange.mutate().request(request).build();
                })
                .defaultIfEmpty(exchange)
                .flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        // 在路由转发前执行
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
