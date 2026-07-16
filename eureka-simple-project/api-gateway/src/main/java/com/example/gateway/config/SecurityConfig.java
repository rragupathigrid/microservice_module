package com.example.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.DelegatingJwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http
    ) {
        return http
                .csrf(
                        ServerHttpSecurity
                                .CsrfSpec::disable
                )

                .authorizeExchange(authorize -> authorize

                        .pathMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/actuator/prometheus",
                                "/fallback/**",
                                "/error"
                        )
                        .permitAll()

                        .pathMatchers(
                                "/actuator",
                                "/actuator/",
                                "/actuator/circuitbreakers",
                                "/actuator/circuitbreakers/**",
                                "/actuator/circuitbreakerevents",
                                "/actuator/circuitbreakerevents/**",
                                "/actuator/metrics",
                                "/actuator/metrics/**"
                        )
                        .hasAuthority("ROLE_ADMIN")

                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/v1/candidates",
                                "/api/v1/candidates/",
                                "/api/v1/applications",
                                "/api/v1/applications/"
                        )
                        .permitAll()

                        .pathMatchers(
                                "/api/v1/candidates/**",
                                "/api/v1/applications/**"
                        )
                        .hasAuthority("ROLE_ADMIN")

                        .anyExchange()
                        .denyAll()
                )

                .oauth2ResourceServer(resourceServer ->
                        resourceServer.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                )

                .build();
    }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>>
    jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter scopeConverter =
                new JwtGrantedAuthoritiesConverter();

        scopeConverter.setAuthoritiesClaimName(
                "scope"
        );

        scopeConverter.setAuthorityPrefix(
                "SCOPE_"
        );

        JwtGrantedAuthoritiesConverter roleConverter =
                new JwtGrantedAuthoritiesConverter();

        roleConverter.setAuthoritiesClaimName(
                "roles"
        );

        roleConverter.setAuthorityPrefix(
                "ROLE_"
        );

        JwtAuthenticationConverter delegate =
                new JwtAuthenticationConverter();

        delegate.setJwtGrantedAuthoritiesConverter(
                new DelegatingJwtGrantedAuthoritiesConverter(
                        scopeConverter,
                        roleConverter
                )
        );

        return new ReactiveJwtAuthenticationConverterAdapter(
                delegate
        );
    }
}