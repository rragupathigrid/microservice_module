package com.example.application.controller;

import com.example.application.dto.ApplicationRequest;
import com.example.application.dto.ApplicationResponse;
import com.example.application.dto.CandidateResponse;
import com.example.application.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/applications")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    public JobApplicationController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @PostMapping
    public ApplicationResponse createApplication(@Valid @RequestBody ApplicationRequest request) {
        return jobApplicationService.createApplication(request);
    }

    @GetMapping
    public List<ApplicationResponse> getAllApplications() {
        return jobApplicationService.getAllApplications();
    }

    @GetMapping("/candidate-load-balance")
    public Map<String, Object> testCandidateLoadBalancing(
            @RequestParam(defaultValue = "10") int count
    ) {
        List<CandidateResponse> responses = jobApplicationService.testCandidateLoadBalancing(count);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Application Service called Candidate Service using Eureka service name");
        result.put("calledUrl", "http://candidate-service/api/v1/candidates/1");
        result.put("totalCalls", responses.size());
        result.put("responses", responses);

        return result;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Application Service is running");
        response.put("service", "application-service");
        return response;
    }
}