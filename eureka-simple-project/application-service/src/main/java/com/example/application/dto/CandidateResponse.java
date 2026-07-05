package com.example.application.dto;

public class CandidateResponse {

    private Long id;
    private String name;
    private String email;
    private String skills;
    private Integer experienceYears;
    private String servedByInstance;
    private String serverPort;

    public Long getId() {
        return id;
    }

    public CandidateResponse setId(Long id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public CandidateResponse setName(String name) {
        this.name = name;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public CandidateResponse setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getSkills() {
        return skills;
    }

    public CandidateResponse setSkills(String skills) {
        this.skills = skills;
        return this;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public CandidateResponse setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
        return this;
    }

    public String getServedByInstance() {
        return servedByInstance;
    }

    public CandidateResponse setServedByInstance(String servedByInstance) {
        this.servedByInstance = servedByInstance;
        return this;
    }

    public String getServerPort() {
        return serverPort;
    }

    public CandidateResponse setServerPort(String serverPort) {
        this.serverPort = serverPort;
        return this;
    }
}