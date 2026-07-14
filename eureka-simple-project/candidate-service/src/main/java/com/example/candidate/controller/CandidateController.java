package com.example.candidate.controller;

import com.example.candidate.dto.CandidateRequest;
import com.example.candidate.dto.CandidateResponse;
import com.example.candidate.service.CandidateService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private static final Logger log =
            LoggerFactory.getLogger(CandidateController.class);

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping
    public CandidateResponse createCandidate(
            @Valid @RequestBody CandidateRequest request
    ) {
        // Do not log email because it is personal information.
        log.info(
                "Received request to create candidate name={}, experienceYears={}",
                request.getName(),
                request.getExperienceYears()
        );

        CandidateResponse response =
                candidateService.createCandidate(request);

        log.info(
                "Candidate created successfully candidateId={}, instance={}",
                response.getId(),
                response.getServedByInstance()
        );

        return response;
    }

    @GetMapping
    public List<CandidateResponse> getAllCandidates() {
        log.info("Received request to fetch all candidates");

        List<CandidateResponse> candidates =
                candidateService.getAllCandidates();

        log.info(
                "Returning {} candidates",
                candidates.size()
        );

        return candidates;
    }

    @GetMapping("/{id}")
    public CandidateResponse getCandidateById(
            @PathVariable Long id
    ) {
        log.info(
                "Received request to fetch candidate candidateId={}",
                id
        );

        CandidateResponse response =
                candidateService.getCandidateById(id);

        log.info(
                "Candidate fetched successfully candidateId={}, instance={}",
                id,
                response.getServedByInstance()
        );

        return response;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        log.info("Candidate service ping endpoint called");

        List<CandidateResponse> candidates =
                candidateService.getAllCandidates();

        Map<String, Object> response = new LinkedHashMap<>();

        response.put(
                "message",
                "Candidate Service is running"
        );

        response.put(
                "totalCandidates",
                candidates.size()
        );

        if (!candidates.isEmpty()) {
            response.put(
                    "servedByInstance",
                    candidates.get(0).getServedByInstance()
            );

            response.put(
                    "serverPort",
                    candidates.get(0).getServerPort()
            );
        }

        log.info(
                "Candidate service ping completed totalCandidates={}",
                candidates.size()
        );

        return response;
    }
}