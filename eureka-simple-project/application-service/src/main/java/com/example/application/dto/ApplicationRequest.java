package com.example.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ApplicationRequest {

    @NotNull(message = "Candidate id is required")
    private Long candidateId;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    public Long getCandidateId() {
        return candidateId;
    }

    public ApplicationRequest setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
        return this;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public ApplicationRequest setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
        return this;
    }
}