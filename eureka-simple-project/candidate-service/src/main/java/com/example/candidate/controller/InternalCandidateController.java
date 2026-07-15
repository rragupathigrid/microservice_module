package com.example.candidate.controller;

import com.example.candidate.dto.CandidateResponse;
import com.example.candidate.service.CandidateService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/candidates")
public class InternalCandidateController {

    private final CandidateService candidateService;

    public InternalCandidateController(
            CandidateService candidateService
    ) {
        this.candidateService =
                candidateService;
    }

    @GetMapping("/{id}")
    public CandidateResponse getCandidateForApplicationService(
            @PathVariable Long id
    ) {
        return candidateService
                .getCandidateById(id);
    }
}