package com.example.application.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;

@Component
public class ServiceTokenProvider {

    private static final Logger log =
            LoggerFactory.getLogger(
                    ServiceTokenProvider.class
            );

    private final RestTemplate authRestTemplate;
    private final String tokenUri;
    private final String clientId;
    private final String clientSecret;
    private final String scope;

    private String cachedToken;

    private Instant refreshAt =
            Instant.EPOCH;

    public ServiceTokenProvider(
            @Qualifier("authRestTemplate")
            RestTemplate authRestTemplate,

            @Value(
                    "${security.service-token.token-uri:"
                            + "http://localhost:9000/oauth2/token}"
            )
            String tokenUri,

            @Value(
                    "${security.service-token.client-id:"
                            + "application-service}"
            )
            String clientId,

            @Value(
                    "${security.service-token.client-secret:"
                            + "application-service-secret}"
            )
            String clientSecret,

            @Value(
                    "${security.service-token.scope:"
                            + "candidate.internal.read}"
            )
            String scope
    ) {
        this.authRestTemplate =
                authRestTemplate;

        this.tokenUri = tokenUri;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.scope = scope;
    }

    public synchronized String getAccessToken() {

        boolean cachedTokenIsValid =
                cachedToken != null
                        && Instant.now()
                        .isBefore(refreshAt);

        if (cachedTokenIsValid) {
            return cachedToken;
        }

        HttpHeaders headers =
                new HttpHeaders();

        headers.setBasicAuth(
                clientId,
                clientSecret
        );

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        MultiValueMap<String, String> form =
                new LinkedMultiValueMap<>();

        form.add(
                "grant_type",
                "client_credentials"
        );

        form.add(
                "scope",
                scope
        );

        ServiceTokenResponse response =
                authRestTemplate.postForObject(
                        tokenUri,
                        new HttpEntity<>(
                                form,
                                headers
                        ),
                        ServiceTokenResponse.class
                );

        if (response == null
                || response.accessToken() == null) {

            throw new IllegalStateException(
                    "Auth Service returned an empty service token"
            );
        }

        cachedToken =
                response.accessToken();

        long refreshAfterSeconds =
                Math.max(
                        response.expiresIn() - 30,
                        1
                );

        refreshAt =
                Instant.now().plusSeconds(
                        refreshAfterSeconds
                );

        log.info(
                "Obtained service token clientId={} scope={}",
                clientId,
                scope
        );

        return cachedToken;
    }
}