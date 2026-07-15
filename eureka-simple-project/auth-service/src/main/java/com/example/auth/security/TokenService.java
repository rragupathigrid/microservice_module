package com.example.auth.security;

import com.example.auth.dto.TokenResponse;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long userTokenTtlSeconds;
    private final long serviceTokenTtlSeconds;
    private final String keyId;

    public TokenService(
            JwtEncoder jwtEncoder,
            RSAKey rsaKey,

            @Value(
                    "${security.jwt.issuer:"
                            + "http://localhost:9000}"
            )
            String issuer,

            @Value(
                    "${security.jwt.user-token-ttl-seconds:900}"
            )
            long userTokenTtlSeconds,

            @Value(
                    "${security.jwt.service-token-ttl-seconds:300}"
            )
            long serviceTokenTtlSeconds
    ) {
        this.jwtEncoder = jwtEncoder;
        this.keyId = rsaKey.getKeyID();
        this.issuer = issuer;
        this.userTokenTtlSeconds =
                userTokenTtlSeconds;
        this.serviceTokenTtlSeconds =
                serviceTokenTtlSeconds;
    }

    public TokenResponse issueUserToken(
            Authentication authentication
    ) {
        Set<String> roles =
                authentication.getAuthorities()
                        .stream()
                        .map(
                                GrantedAuthority::getAuthority
                        )
                        .filter(authority ->
                                authority.startsWith("ROLE_")
                        )
                        .map(authority ->
                                authority.substring(
                                        "ROLE_".length()
                                )
                        )
                        .collect(
                                Collectors.toUnmodifiableSet()
                        );

        Set<String> scopes =
                roles.contains("ADMIN")
                        ? Set.of(
                        "candidate.admin",
                        "application.admin"
                )
                        : Set.of();

        return issueToken(
                authentication.getName(),
                roles,
                scopes,
                "user",
                userTokenTtlSeconds,
                null
        );
    }

    public TokenResponse issueServiceToken(
            String clientId,
            Set<String> scopes
    ) {
        return issueToken(
                clientId,
                Set.of(),
                scopes,
                "service",
                serviceTokenTtlSeconds,
                clientId
        );
    }

    private TokenResponse issueToken(
            String subject,
            Set<String> roles,
            Set<String> scopes,
            String tokenType,
            long ttlSeconds,
            String clientId
    ) {
        Instant issuedAt = Instant.now();

        Instant expiresAt =
                issuedAt.plusSeconds(ttlSeconds);

        String scope =
                String.join(" ", scopes);

        JwtClaimsSet.Builder claimsBuilder =
                JwtClaimsSet.builder()
                        .issuer(issuer)
                        .issuedAt(issuedAt)
                        .expiresAt(expiresAt)
                        .subject(subject)
                        .claim("roles", roles)
                        .claim("scope", scope)
                        .claim(
                                "token_type",
                                tokenType
                        );

        if (clientId != null) {
            claimsBuilder.claim(
                    "client_id",
                    clientId
            );
        }

        JwsHeader header =
                JwsHeader.with(
                                SignatureAlgorithm.RS256
                        )
                        .keyId(keyId)
                        .type("JWT")
                        .build();

        String token =
                jwtEncoder.encode(
                        JwtEncoderParameters.from(
                                header,
                                claimsBuilder.build()
                        )
                ).getTokenValue();

        return new TokenResponse(
                token,
                "Bearer",
                ttlSeconds,
                scope
        );
    }
}