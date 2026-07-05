package com.example.candidate.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String skills;
    private Integer experienceYears;

    public Candidate() {
    }

    public Candidate(String name, String email, String skills, Integer experienceYears) {
        this.name = name;
        this.email = email;
        this.skills = skills;
        this.experienceYears = experienceYears;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Candidate setName(String name) {
        this.name = name;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public Candidate setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getSkills() {
        return skills;
    }

    public Candidate setSkills(String skills) {
        this.skills = skills;
        return this;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public Candidate setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
        return this;
    }
}