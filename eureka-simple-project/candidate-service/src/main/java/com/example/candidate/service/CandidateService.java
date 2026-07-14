package com.example.candidate.service;

import com.example.candidate.dto.CandidateRequest;
import com.example.candidate.dto.CandidateResponse;
import com.example.candidate.entity.Candidate;
import com.example.candidate.repository.CandidateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateService {

    private static final Logger log =
            LoggerFactory.getLogger(CandidateService.class);

    private final CandidateRepository candidateRepository;

    @Value("${app.instance-name:unknown-instance}")
    private String instanceName;

    @Value("${server.port:8082}")
    private String serverPort;

    public CandidateService(
            CandidateRepository candidateRepository
    ) {
        this.candidateRepository = candidateRepository;
    }

    public CandidateResponse createCandidate(
            CandidateRequest request
    ) {
        log.info(
                "Creating candidate name={}, instance={}",
                request.getName(),
                instanceName
        );

        Candidate candidate = new Candidate(
                request.getName(),
                request.getEmail(),
                request.getSkills(),
                request.getExperienceYears()
        );

        try {
            Candidate savedCandidate =
                    candidateRepository.save(candidate);

            log.info(
                    "Candidate saved successfully candidateId={}, instance={}",
                    savedCandidate.getId(),
                    instanceName
            );

            return mapToResponse(savedCandidate);

        } catch (RuntimeException exception) {
            log.error(
                    "Failed to create candidate name={}, instance={}, reason={}",
                    request.getName(),
                    instanceName,
                    exception.getMessage(),
                    exception
            );

            throw exception;
        }
    }

    public List<CandidateResponse> getAllCandidates() {
        log.info(
                "Fetching all candidates instance={}",
                instanceName
        );

        List<CandidateResponse> candidates =
                candidateRepository.findAll()
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        log.info(
                "Fetched {} candidates instance={}",
                candidates.size(),
                instanceName
        );

        return candidates;
    }

    public CandidateResponse getCandidateById(Long id) {
        log.info(
                "Fetching candidate candidateId={}, instance={}",
                id,
                instanceName
        );

        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn(
                            "Candidate not found candidateId={}, instance={}",
                            id,
                            instanceName
                    );

                    return new RuntimeException(
                            "Candidate not found with id: " + id
                    );
                });

        log.info(
                "Candidate found candidateId={}, instance={}",
                candidate.getId(),
                instanceName
        );

        return mapToResponse(candidate);
    }

    private CandidateResponse mapToResponse(
            Candidate candidate
    ) {
        log.debug(
                "Mapping candidate entity to response candidateId={}",
                candidate.getId()
        );

        return new CandidateResponse()
                .setId(candidate.getId())
                .setName(candidate.getName())
                .setEmail(candidate.getEmail())
                .setSkills(candidate.getSkills())
                .setExperienceYears(
                        candidate.getExperienceYears()
                )
                .setServedByInstance(instanceName)
                .setServerPort(serverPort);
    }
}