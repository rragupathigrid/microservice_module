package com.example.application.config;

import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Bean
    @LoadBalanced
    @Qualifier("candidateRestTemplate")
    public RestTemplate candidateRestTemplate(
            RestTemplateBuilder builder,

            @Value(
                    "${http.client.candidate.connect-timeout:2s}"
            )
            Duration connectTimeout,

            @Value(
                    "${http.client.candidate.read-timeout:3s}"
            )
            Duration readTimeout
    ) {
        return builder
                .connectTimeout(connectTimeout)
                .readTimeout(readTimeout)
                .build();
    }

    @Bean
    @Qualifier("authRestTemplate")
    public RestTemplate authRestTemplate(
            RestTemplateBuilder builder,

            @Value(
                    "${http.client.auth.connect-timeout:2s}"
            )
            Duration connectTimeout,

            @Value(
                    "${http.client.auth.read-timeout:3s}"
            )
            Duration readTimeout
    ) {
        return builder
                .connectTimeout(connectTimeout)
                .readTimeout(readTimeout)
                .build();
    }
}