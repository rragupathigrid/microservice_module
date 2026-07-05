package com.example.candidate.service;

import com.example.candidate.dto.CandidateRequest;
import com.example.candidate.dto.CandidateResponse;
import com.example.candidate.entity.Candidate;
import com.example.candidate.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    @Value("${app.instance-name}")
    private String instanceName;

    @Value("${server.port}")
    private String serverPort;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    public CandidateResponse createCandidate(CandidateRequest request) {
        Candidate candidate = new Candidate(
                request.getName(),
                request.getEmail(),
                request.getSkills(),
                request.getExperienceYears()
        );

        Candidate savedCandidate = candidateRepository.save(candidate);
        return mapToResponse(savedCandidate);
    }

    public List<CandidateResponse> getAllCandidates() {
        return candidateRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CandidateResponse getCandidateById(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));

        return mapToResponse(candidate);
    }

    private CandidateResponse mapToResponse(Candidate candidate) {
        return new CandidateResponse()
                .setId(candidate.getId())
                .setName(candidate.getName())
                .setEmail(candidate.getEmail())
                .setSkills(candidate.getSkills())
                .setExperienceYears(candidate.getExperienceYears())
                .setServedByInstance(instanceName)
                .setServerPort(serverPort);
    }
}