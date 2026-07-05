package com.example.application.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private String jobTitle;
    private String status;
    private String servedByCandidateInstance;
    private LocalDateTime createdAt;

    public JobApplication() {
    }

    public Long getId() {
        return id;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public JobApplication setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
        return this;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public JobApplication setCandidateName(String candidateName) {
        this.candidateName = candidateName;
        return this;
    }

    public String getCandidateEmail() {
        return candidateEmail;
    }

    public JobApplication setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
        return this;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public JobApplication setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
        return this;
    }

    public String getStatus() {
        return status;
    }

    public JobApplication setStatus(String status) {
        this.status = status;
        return this;
    }

    public String getServedByCandidateInstance() {
        return servedByCandidateInstance;
    }

    public JobApplication setServedByCandidateInstance(String servedByCandidateInstance) {
        this.servedByCandidateInstance = servedByCandidateInstance;
        return this;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public JobApplication setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        return this;
    }
}