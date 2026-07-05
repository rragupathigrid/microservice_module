package com.example.candidate.controller;

import com.example.candidate.dto.CandidateRequest;
import com.example.candidate.dto.CandidateResponse;
import com.example.candidate.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping
    public CandidateResponse createCandidate(@Valid @RequestBody CandidateRequest request) {
        return candidateService.createCandidate(request);
    }

    @GetMapping
    public List<CandidateResponse> getAllCandidates() {
        return candidateService.getAllCandidates();
    }

    @GetMapping("/{id}")
    public CandidateResponse getCandidateById(@PathVariable Long id) {
        return candidateService.getCandidateById(id);
    }

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        List<CandidateResponse> candidates = candidateService.getAllCandidates();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Candidate Service is running");
        response.put("totalCandidates", candidates.size());

        if (!candidates.isEmpty()) {
            response.put("servedByInstance", candidates.get(0).getServedByInstance());
            response.put("serverPort", candidates.get(0).getServerPort());
        }

        return response;
    }
}