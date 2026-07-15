package com.example.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class ServiceClientRegistry {

    private final PasswordEncoder passwordEncoder;

    private final Map<String, ServiceClient> clients;

    public ServiceClientRegistry(
            PasswordEncoder passwordEncoder,

            @Value(
                    "${security.clients.application-service.secret:"
                            + "application-service-secret}"
            )
            String applicationServiceSecret
    ) {
        this.passwordEncoder = passwordEncoder;

        this.clients = Map.of(
                "application-service",
                new ServiceClient(
                        passwordEncoder.encode(
                                applicationServiceSecret
                        ),
                        Set.of(
                                "candidate.internal.read"
                        )
                )
        );
    }

    public Set<String> authenticate(
            String clientId,
            String rawClientSecret,
            Set<String> requestedScopes
    ) {
        ServiceClient client =
                clients.get(clientId);

        boolean invalidClient =
                client == null
                        || !passwordEncoder.matches(
                        rawClientSecret,
                        client.encodedSecret()
                );

        if (invalidClient) {
            throw new InvalidClientException(
                    "Invalid client credentials"
            );
        }

        if (!client.allowedScopes()
                .containsAll(requestedScopes)) {

            throw new InvalidClientException(
                    "Requested scope is not allowed"
            );
        }

        return requestedScopes;
    }

    private record ServiceClient(
            String encodedSecret,
            Set<String> allowedScopes
    ) {
    }

    public static class InvalidClientException
            extends RuntimeException {

        public InvalidClientException(
                String message
        ) {
            super(message);
        }
    }
}