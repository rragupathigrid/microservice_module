package com.example.candidate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CandidateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Skills are required")
    private String skills;

    @NotNull(message = "Experience years is required")
    private Integer experienceYears;

    public String getName() {
        return name;
    }

    public CandidateRequest setName(String name) {
        this.name = name;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public CandidateRequest setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getSkills() {
        return skills;
    }

    public CandidateRequest setSkills(String skills) {
        this.skills = skills;
        return this;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public CandidateRequest setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
        return this;
    }
}