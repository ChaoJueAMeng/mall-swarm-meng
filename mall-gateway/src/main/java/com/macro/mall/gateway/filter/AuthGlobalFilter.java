package com.macro.mall.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.constant.AuthConstant;
import com.macro.mall.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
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
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private static final List<String> WHITE_LIST = Arrays.asList(
            "/mall-admin/admin/login",
            "/mall-admin/admin/loadByUsername",
            "/mall-portal/sso/login",
            "/mall-portal/sso/register",
            "/mall-portal/sso/loadByUsername",
            "/mall-auth/oauth/token",
            "/mall-search/esProduct/search",
            "/mall-search/esProduct/importAll",
            "/mall-demo/hello"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (isWhiteListed(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(AuthConstant.JWT_TOKEN_HEADER);
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(AuthConstant.JWT_TOKEN_PREFIX)) {
            return unauthorized(exchange.getResponse(), "缺少或非法的 Authorization 头");
        }

        String token = authHeader.substring(AuthConstant.JWT_TOKEN_PREFIX.length()).trim();
        try {
            Claims claims = JwtUtil.parseToken(token);
            String username = JwtUtil.getUsername(claims);
            Long userId = JwtUtil.getUserId(claims);
            String clientType = JwtUtil.getClientType(claims);

            ServerHttpRequest request = exchange.getRequest().mutate()
                    .header(AuthConstant.USER_HEADER, username == null ? "" : username)
                    .header(AuthConstant.USER_ID_HEADER, userId == null ? "" : String.valueOf(userId))
                    .header(AuthConstant.CLIENT_TYPE_HEADER, clientType == null ? "" : clientType)
                    .build();
            return chain.filter(exchange.mutate().request(request).build());
        } catch (Exception e) {
            return unauthorized(exchange.getResponse(), "token 无效或已过期");
        }
    }

    private boolean isWhiteListed(String path) {
        for (String pattern : WHITE_LIST) {
            if (pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(CommonResult.unauthorized(message));
        } catch (JsonProcessingException e) {
            bytes = ("{\"code\":401,\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
