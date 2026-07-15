package com.example.application.client;

import com.example.application.dto.CandidateResponse;
import com.example.application.security.ServiceTokenProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CandidateClient {

    private final RestTemplate candidateRestTemplate;

    private final ServiceTokenProvider serviceTokenProvider;

    public CandidateClient(
            @Qualifier("candidateRestTemplate")
            RestTemplate candidateRestTemplate,

            ServiceTokenProvider serviceTokenProvider
    ) {
        this.candidateRestTemplate =
                candidateRestTemplate;

        this.serviceTokenProvider =
                serviceTokenProvider;
    }

    public CandidateResponse getCandidateById(
            Long candidateId
    ) {
        HttpHeaders headers =
                new HttpHeaders();

        headers.setBearerAuth(
                serviceTokenProvider.getAccessToken()
        );

        ResponseEntity<CandidateResponse> response =
                candidateRestTemplate.exchange(
                        "http://candidate-service"
                                + "/internal/candidates/{id}",

                        HttpMethod.GET,

                        new HttpEntity<>(headers),

                        CandidateResponse.class,

                        candidateId
                );

        if (response.getBody() == null) {
            throw new IllegalStateException(
                    "Candidate Service returned an empty response"
            );
        }

        return response.getBody();
    }
}