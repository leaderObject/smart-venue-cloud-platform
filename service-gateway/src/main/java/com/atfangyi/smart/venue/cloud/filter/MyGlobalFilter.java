package com.atfangyi.smart.venue.cloud.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/*
 * @Author:  方毅
 * @date:  2025/9/18 15:23
 */
//@Component
public class MyGlobalFilter implements GlobalFilter, Ordered {

    private AntPathMatcher antPathMatcher = new AntPathMatcher();


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        if (antPathMatcher.match("/admin/user/**", path)) {
            //放行
            return chain.filter(exchange);
        } else {
            ServerHttpResponse response = exchange.getResponse();
            List<String> strings = request.getHeaders().get("X-Token");
            if (strings == null) {
                //没有权限
                response.setStatusCode(HttpStatus.SEE_OTHER);
                response.getHeaders().add(HttpHeaders.LOCATION,"http://localhost:9528/");
               return   response.setComplete();
            } else {
                return chain.filter(exchange);
            }
        }

    }

    @Override
    public int getOrder() {
        return 0;
    }
}
