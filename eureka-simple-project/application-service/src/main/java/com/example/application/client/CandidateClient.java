package com.example.application.client;

import com.example.application.dto.CandidateResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CandidateClient {

    private final RestTemplate restTemplate;

    public CandidateClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CandidateResponse getCandidateById(Long candidateId) {
        return restTemplate.getForObject(
                "http://candidate-service/api/v1/candidates/" + candidateId,
                CandidateResponse.class
        );
    }
}