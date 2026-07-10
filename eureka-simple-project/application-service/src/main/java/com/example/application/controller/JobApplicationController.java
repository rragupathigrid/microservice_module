package com.example.application.controller;

import com.example.application.dto.ApplicationRequest;
import com.example.application.dto.ApplicationResponse;
import com.example.application.dto.CandidateResponse;
import com.example.application.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/applications")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    @Value("${app.load-balancer.algorithm:round-robin}")
    private String loadBalancerAlgorithm;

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
        List<CandidateResponse> responses =
                jobApplicationService.testCandidateLoadBalancing(count);

        Map<String, Long> distribution = responses.stream()
                .collect(Collectors.groupingBy(
                        CandidateResponse::getServedByInstance,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Application Service called Candidate Service using Eureka service name and Spring Cloud LoadBalancer");
        result.put("loadBalancerAlgorithm", loadBalancerAlgorithm);
        result.put("calledUrl", "http://candidate-service/api/v1/candidates/1");
        result.put("totalCalls", responses.size());
        result.put("distribution", distribution);
        result.put("responses", responses);

        return result;
    }

    @GetMapping("/load-balancer-info")
    public Map<String, Object> loadBalancerInfo() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("targetService", "candidate-service");
        response.put("clientService", "application-service");
        response.put("implementation", "Spring Cloud LoadBalancer with @LoadBalanced RestTemplate");
        response.put("algorithm", loadBalancerAlgorithm);
        response.put("testUrl", "/api/v1/applications/candidate-load-balance?count=10");
        return response;
    }

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Application Service is running");
        response.put("service", "application-service");
        response.put("loadBalancerAlgorithm", loadBalancerAlgorithm);
        return response;
    }
}