package com.example.application.service;

import com.example.application.client.CandidateClient;
import com.example.application.dto.ApplicationRequest;
import com.example.application.dto.ApplicationResponse;
import com.example.application.dto.CandidateResponse;
import com.example.application.entity.JobApplication;
import com.example.application.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final CandidateClient candidateClient;

    @Value("${app.instance-name}")
    private String applicationServiceInstance;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            CandidateClient candidateClient
    ) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.candidateClient = candidateClient;
    }

    public ApplicationResponse createApplication(ApplicationRequest request) {
        CandidateResponse candidate = candidateClient.getCandidateById(request.getCandidateId());

        JobApplication jobApplication = new JobApplication()
                .setCandidateId(candidate.getId())
                .setCandidateName(candidate.getName())
                .setCandidateEmail(candidate.getEmail())
                .setJobTitle(request.getJobTitle())
                .setStatus("APPLIED")
                .setServedByCandidateInstance(candidate.getServedByInstance())
                .setCreatedAt(LocalDateTime.now());

        JobApplication savedApplication = jobApplicationRepository.save(jobApplication);

        return mapToResponse(savedApplication);
    }

    public List<ApplicationResponse> getAllApplications() {
        return jobApplicationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<CandidateResponse> testCandidateLoadBalancing(int count) {
        int safeCount = Math.min(Math.max(count, 1), 50);

        List<CandidateResponse> responses = new ArrayList<>();

        for (int i = 1; i <= safeCount; i++) {
            CandidateResponse candidateResponse = candidateClient.getCandidateById(1L);
            responses.add(candidateResponse);
        }

        return responses;
    }

    private ApplicationResponse mapToResponse(JobApplication jobApplication) {
        return new ApplicationResponse()
                .setId(jobApplication.getId())
                .setCandidateId(jobApplication.getCandidateId())
                .setCandidateName(jobApplication.getCandidateName())
                .setCandidateEmail(jobApplication.getCandidateEmail())
                .setJobTitle(jobApplication.getJobTitle())
                .setStatus(jobApplication.getStatus())
                .setApplicationServiceInstance(applicationServiceInstance)
                .setServedByCandidateInstance(jobApplication.getServedByCandidateInstance())
                .setCreatedAt(jobApplication.getCreatedAt());
    }
}