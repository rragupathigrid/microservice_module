package com.example.application.dto;

import java.time.LocalDateTime;

public class ApplicationResponse {

    private Long id;
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private String jobTitle;
    private String status;
    private String applicationServiceInstance;
    private String servedByCandidateInstance;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public ApplicationResponse setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public ApplicationResponse setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
        return this;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public ApplicationResponse setCandidateName(String candidateName) {
        this.candidateName = candidateName;
        return this;
    }

    public String getCandidateEmail() {
        return candidateEmail;
    }

    public ApplicationResponse setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
        return this;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public ApplicationResponse setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public ApplicationResponse setStatus(String status) {
        this.status = status;
        return this;
    }

    public String getApplicationServiceInstance() {
        return applicationServiceInstance;
    }

    public ApplicationResponse setApplicationServiceInstance(String applicationServiceInstance) {
        this.applicationServiceInstance = applicationServiceInstance;
        return this;
    }

    public String getServedByCandidateInstance() {
        return servedByCandidateInstance;
    }

    public ApplicationResponse setServedByCandidateInstance(String servedByCandidateInstance) {
        this.servedByCandidateInstance = servedByCandidateInstance;
        return this;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ApplicationResponse setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }
}
