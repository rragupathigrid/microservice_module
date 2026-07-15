package com.example.application.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    @LoadBalanced
    @Qualifier("candidateRestTemplate")
    public RestTemplate candidateRestTemplate(
            RestTemplateBuilder restTemplateBuilder
    ) {
        return restTemplateBuilder.build();
    }

    @Bean
    @Qualifier("authRestTemplate")
    public RestTemplate authRestTemplate(
            RestTemplateBuilder restTemplateBuilder
    ) {
        return restTemplateBuilder.build();
    }
}