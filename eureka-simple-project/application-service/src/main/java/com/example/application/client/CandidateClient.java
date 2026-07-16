package com.example.application.client;

import com.example.application.dto.CandidateResponse;
import com.example.application.exception.CandidateServiceCommunicationException;
import com.example.application.exception.DownstreamServiceUnavailableException;
import com.example.application.security.ServiceTokenProvider;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class CandidateClient {

    private static final Logger log =
            LoggerFactory.getLogger(CandidateClient.class);

    private static final String RESILIENCE_INSTANCE =
            "candidateService";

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

    @CircuitBreaker(name = RESILIENCE_INSTANCE)
    @Retry(
            name = RESILIENCE_INSTANCE,
            fallbackMethod = "getCandidateFallback"
    )
    @Bulkhead(
            name = RESILIENCE_INSTANCE,
            type = Bulkhead.Type.SEMAPHORE
    )
    public CandidateResponse getCandidateById(
            Long candidateId
    ) {
        try {
            HttpHeaders headers = new HttpHeaders();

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

            CandidateResponse body = response.getBody();

            if (body == null) {
                throw new CandidateServiceCommunicationException(
                        "Candidate Service returned an empty response",
                        null
                );
            }

            return body;

        } catch (HttpClientErrorException exception) {
            // Do not retry 400, 401, 403 or 404 errors.
            throw exception;

        } catch (
                RestClientException |
                IllegalStateException exception
        ) {
            // Includes timeout, connection failure, 5xx and
            // "No instances available" errors.
            throw new CandidateServiceCommunicationException(
                    "Unable to communicate with Candidate Service",
                    exception
            );
        }
    }

    private CandidateResponse getCandidateFallback(
            Long candidateId,
            HttpClientErrorException exception
    ) {
        throw exception;
    }

    private CandidateResponse getCandidateFallback(
            Long candidateId,
            DownstreamServiceUnavailableException exception
    ) {
        throw exception;
    }

    private CandidateResponse getCandidateFallback(
            Long candidateId,
            Throwable throwable
    ) {
        log.error(
                "Candidate Service call failed after retries "
                        + "or circuit is open. candidateId={}",
                candidateId,
                throwable
        );

        throw new DownstreamServiceUnavailableException(
                "Candidate Service is temporarily unavailable. "
                        + "Please try again later.",
                throwable
        );
    }
}