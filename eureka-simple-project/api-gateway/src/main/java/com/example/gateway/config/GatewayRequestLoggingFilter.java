package com.example.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class GatewayRequestLoggingFilter implements WebFilter {

    private static final Logger log =
            LoggerFactory.getLogger(GatewayRequestLoggingFilter.class);

    @Value("${app.instance-name:unknown-instance}")
    private String instanceName;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            WebFilterChain chain
    ) {

        long startedAt = System.currentTimeMillis();

        return chain.filter(exchange)
                .doFinally(signalType -> {

                    long durationMs =
                            System.currentTimeMillis() - startedAt;

                    HttpStatusCode status =
                            exchange.getResponse().getStatusCode();

                    int statusCode =
                            status == null ? 200 : status.value();

                    log.info(
                            "HTTP {} {} -> {} in {} ms; instance={}",
                            exchange.getRequest().getMethod(),
                            exchange.getRequest().getPath().value(),
                            statusCode,
                            durationMs,
                            instanceName
                    );
                });
    }
}