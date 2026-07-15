package com.example.auth.controller;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.TokenResponse;
import com.example.auth.security.ServiceClientRegistry;
import com.example.auth.security.TokenService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
public class AuthController {

    private static final Logger log =
            LoggerFactory.getLogger(
                    AuthController.class
            );

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final ServiceClientRegistry serviceClientRegistry;

    public AuthController(
            AuthenticationManager authenticationManager,
            TokenService tokenService,
            ServiceClientRegistry serviceClientRegistry
    ) {
        this.authenticationManager =
                authenticationManager;

        this.tokenService = tokenService;

        this.serviceClientRegistry =
                serviceClientRegistry;
    }

    @PostMapping(
            path = "/api/v1/auth/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public TokenResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            UsernamePasswordAuthenticationToken
                                    .unauthenticated(
                                            request.username(),
                                            request.password()
                                    )
                    );

            log.info(
                    "JWT issued for user username={}",
                    request.username()
            );

            return tokenService.issueUserToken(
                    authentication
            );

        } catch (AuthenticationException exception) {
            log.warn(
                    "Login failed for username={}",
                    request.username()
            );

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }
    }

    @PostMapping(
            path = "/oauth2/token",
            consumes =
                    MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public TokenResponse clientCredentialsToken(
            @RequestHeader(HttpHeaders.AUTHORIZATION)
            String authorization,

            @RequestParam("grant_type")
            String grantType,

            @RequestParam(
                    value = "scope",
                    defaultValue = ""
            )
            String scope
    ) {
        if (!"client_credentials".equals(grantType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only client_credentials grant is supported"
            );
        }

        ClientCredentials credentials =
                decodeBasicCredentials(
                        authorization
                );

        Set<String> requestedScopes =
                Arrays.stream(
                                scope.split("\\s+")
                        )
                        .filter(StringUtils::hasText)
                        .collect(
                                Collectors.toUnmodifiableSet()
                        );

        try {
            Set<String> approvedScopes =
                    serviceClientRegistry.authenticate(
                            credentials.clientId(),
                            credentials.clientSecret(),
                            requestedScopes
                    );

            log.info(
                    "Service JWT issued clientId={} scopes={}",
                    credentials.clientId(),
                    approvedScopes
            );

            return tokenService.issueServiceToken(
                    credentials.clientId(),
                    approvedScopes
            );

        } catch (
                ServiceClientRegistry
                        .InvalidClientException exception
        ) {
            log.warn(
                    "Service token request rejected clientId={}",
                    credentials.clientId()
            );

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    exception.getMessage()
            );
        }
    }

    private ClientCredentials decodeBasicCredentials(
            String authorization
    ) {
        boolean basicHeaderMissing =
                !StringUtils.hasText(authorization)
                        || !authorization.startsWith(
                        "Basic "
                );

        if (basicHeaderMissing) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "HTTP Basic client authentication is required"
            );
        }

        try {
            String decoded = new String(
                    Base64.getDecoder().decode(
                            authorization.substring(6)
                    ),
                    StandardCharsets.UTF_8
            );

            int separator =
                    decoded.indexOf(':');

            if (separator <= 0) {
                throw new IllegalArgumentException(
                        "Malformed credentials"
                );
            }

            return new ClientCredentials(
                    decoded.substring(0, separator),
                    decoded.substring(separator + 1)
            );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid HTTP Basic credentials"
            );
        }
    }

    private record ClientCredentials(
            String clientId,
            String clientSecret
    ) {
    }
}