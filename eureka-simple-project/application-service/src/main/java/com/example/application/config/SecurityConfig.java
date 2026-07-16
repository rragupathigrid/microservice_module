package com.example.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.DelegatingJwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(authorize ->
                        authorize

                                .requestMatchers(
                                        "/actuator/health",
                                        "/actuator/info",
                                        "/actuator/prometheus",
                                        "/error"
                                )
                                .permitAll()

                                .requestMatchers(
                                        "/actuator/circuitbreakers",
                                        "/actuator/circuitbreakers/**",
                                        "/actuator/circuitbreakerevents",
                                        "/actuator/circuitbreakerevents/**",
                                        "/actuator/retries",
                                        "/actuator/retries/**",
                                        "/actuator/retryevents",
                                        "/actuator/retryevents/**",
                                        "/actuator/bulkheads",
                                        "/actuator/bulkheads/**",
                                        "/actuator/bulkheadevents",
                                        "/actuator/bulkheadevents/**"
                                ).hasRole("ADMIN")

                                // Application submission is public
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/applications",
                                        "/api/v1/applications/"
                                )
                                .permitAll()

                                // Every remaining application endpoint is ADMIN-only
                                .requestMatchers(
                                        "/api/v1/applications/**"
                                )
                                .hasRole("ADMIN")

                                .anyRequest()
                                .denyAll()
                )

                .oauth2ResourceServer(resourceServer ->
                        resourceServer.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    private Converter<Jwt, AbstractAuthenticationToken>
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

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                new DelegatingJwtGrantedAuthoritiesConverter(
                        scopeConverter,
                        roleConverter
                )
        );

        return converter;
    }
}