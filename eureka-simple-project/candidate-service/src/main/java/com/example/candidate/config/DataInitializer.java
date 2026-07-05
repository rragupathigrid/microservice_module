package com.example.candidate.config;

import com.example.candidate.entity.Candidate;
import com.example.candidate.repository.CandidateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CandidateRepository candidateRepository;

    public DataInitializer(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Override
    public void run(String... args) {
        if (candidateRepository.count() == 0) {
            candidateRepository.save(new Candidate(
                    "Ravi Kumar",
                    "ravi@gmail.com",
                    "Java, Spring Boot, Docker",
                    2
            ));

            candidateRepository.save(new Candidate(
                    "Priya Sharma",
                    "priya@gmail.com",
                    "React, JavaScript, HTML, CSS",
                    1
            ));
        }
    }
}