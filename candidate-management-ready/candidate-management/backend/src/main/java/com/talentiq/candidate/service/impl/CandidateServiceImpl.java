
package com.talentiq.candidate.service.impl;

import com.talentiq.candidate.dto.CandidateRequest;
import com.talentiq.candidate.dto.CandidateResponse;
import com.talentiq.candidate.entity.Candidate;
import com.talentiq.candidate.entity.CandidateStatus;
import com.talentiq.candidate.entity.Skill;
import com.talentiq.candidate.exception.DuplicateResourceException;
import com.talentiq.candidate.exception.ResourceNotFoundException;
import com.talentiq.candidate.repository.CandidateRepository;
import com.talentiq.candidate.repository.SkillRepository;
import com.talentiq.candidate.service.CandidateService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final SkillRepository skillRepository;

    // CREATE CANDIDATE
    @Override
    public CandidateResponse createCandidate(CandidateRequest request) {

        log.info("Creating candidate with email: {}", request.getEmail());

        String email = normalize(request.getEmail());

        if (candidateRepository.existsByEmailIgnoreCase(email)) {
            log.warn("Candidate creation failed. Duplicate email detected");
            throw new DuplicateResourceException(
                    "Candidate email already exists"
            );
        }

        Candidate candidate = new Candidate();

        updateCandidateFields(candidate, request);
        candidate.setEmail(email);

        Candidate savedCandidate = candidateRepository.save(candidate);

        log.info("Candidate created successfully with ID: {}",
                savedCandidate.getId());

        return mapToResponse(savedCandidate);
    }

    // GET ALL CANDIDATES
    @Override
    @Transactional(readOnly = true)
    public List<CandidateResponse> getAllCandidates() {

        log.info("Fetching all candidates");

        List<CandidateResponse> candidates =
                candidateRepository.findAll()
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        log.debug("Total candidates fetched: {}", candidates.size());

        return candidates;
    }

    // GET ALL CANDIDATES WITH PAGINATION
    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponse> getAllCandidates(Pageable pageable) {

        log.info("Fetching candidates. Page: {}, Size: {}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<CandidateResponse> result =
                candidateRepository.findAll(pageable)
                        .map(this::mapToResponse);

        log.debug("Total matching candidates: {}",
                result.getTotalElements());

        return result;
    }

    // GET CANDIDATE BY ID
    @Override
    @Transactional(readOnly = true)
    public CandidateResponse getCandidateById(Long id) {

        log.info("Fetching candidate with ID: {}", id);

        Candidate candidate = getCandidate(id);

        return mapToResponse(candidate);
    }

    // UPDATE CANDIDATE
    @Override
    public CandidateResponse updateCandidate(
            Long id, CandidateRequest request) {

        log.info("Updating candidate with ID: {}", id);

        Candidate candidate = getCandidate(id);

        String email = normalize(request.getEmail());

        boolean emailUsedByAnotherCandidate =
                candidateRepository.findByEmailIgnoreCase(email)
                        .filter(existing -> !existing.getId().equals(id))
                        .isPresent();

        if (emailUsedByAnotherCandidate) {
            log.warn("Candidate update failed due to duplicate email");
            throw new DuplicateResourceException(
                    "Candidate email already exists"
            );
        }

        updateCandidateFields(candidate, request);
        candidate.setEmail(email);

        Candidate updatedCandidate =
                candidateRepository.save(candidate);

        log.info("Candidate updated successfully. ID: {}",
                updatedCandidate.getId());

        return mapToResponse(updatedCandidate);
    }

    // DELETE CANDIDATE
    @Override
    public void deleteCandidate(Long id) {

        log.info("Deleting candidate with ID: {}", id);

        Candidate candidate = getCandidate(id);

        candidateRepository.delete(candidate);

        log.info("Candidate deleted successfully. ID: {}", id);
    }

    // SEARCH CANDIDATES
    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponse> searchCandidates(
            String keyword, Pageable pageable) {

        log.info("Searching candidates using keyword");

        if (keyword == null || keyword.trim().isEmpty()) {
            log.warn("Candidate search rejected: empty keyword");
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty"
            );
        }

        Page<CandidateResponse> result =
                candidateRepository.searchCandidates(
                                keyword.trim(), pageable)
                        .map(this::mapToResponse);

        log.debug("Search returned {} candidates",
                result.getTotalElements());

        return result;
    }

    // FILTER CANDIDATES
    @Override
    @Transactional(readOnly = true)
    public Page<CandidateResponse> filterCandidates(
            String location,
            String skill,
            BigDecimal minExperience,
            BigDecimal maxExperience,
            CandidateStatus status,
            Integer maxNoticePeriod,
            Pageable pageable) {

        log.info("Filtering candidates. Location: {}, Status: {}",
                location, status);

        if (minExperience != null && maxExperience != null
                && minExperience.compareTo(maxExperience) > 0) {

            log.warn("Invalid candidate filter: minimum experience exceeds maximum");

            throw new IllegalArgumentException(
                    "Minimum experience cannot be greater than maximum experience"
            );
        }

        location = (location == null || location.isBlank())
                ? null : location.trim();

        skill = (skill == null || skill.isBlank())
                ? null : skill.trim().toLowerCase(Locale.ROOT);

        Page<CandidateResponse> result =
                candidateRepository.filterCandidates(
                        location,
                        skill,
                        minExperience,
                        maxExperience,
                        status,
                        maxNoticePeriod,
                        pageable
                ).map(this::mapToResponse);

        log.debug("Filter returned {} candidates",
                result.getTotalElements());

        return result;
    }

    // FIND CANDIDATE OR THROW EXCEPTION
    private Candidate getCandidate(Long id) {

        return candidateRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Candidate not found. ID: {}", id);

                    return new ResourceNotFoundException(
                            "Candidate not found with ID: " + id
                    );
                });
    }

    // UPDATE CANDIDATE FIELDS
    private void updateCandidateFields(
            Candidate candidate, CandidateRequest request) {

        candidate.setFirstName(request.getFirstName());
        candidate.setLastName(request.getLastName());
        candidate.setMobileNumber(request.getMobileNumber());
        candidate.setDateOfBirth(request.getDateOfBirth());
        candidate.setLocation(request.getLocation());
        candidate.setTotalExperience(request.getTotalExperience());
        candidate.setCurrentCompany(request.getCurrentCompany());
        candidate.setCurrentDesignation(request.getCurrentDesignation());
        candidate.setNoticePeriod(request.getNoticePeriod());
        candidate.setHighestQualification(request.getHighestQualification());
        candidate.setResumeUrl(request.getResumeUrl());
        candidate.setRecruiterNotes(request.getRecruiterNotes());

        candidate.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : candidate.getStatus() != null
                        ? candidate.getStatus()
                        : CandidateStatus.APPLIED
        );

        candidate.setSkills(resolveSkills(request.getSkills()));
    }

    // RESOLVE SKILLS
    private Set<Skill> resolveSkills(Set<String> skillNames) {

        if (skillNames == null) {
            return Set.of();
        }

        return skillNames.stream()
                .map(String::trim)
                .filter(name -> !name.isBlank())
                .map(name -> {
                    String normalizedName =
                            name.toLowerCase(Locale.ROOT);

                    return skillRepository
                            .findByNameIgnoreCase(normalizedName)
                            .orElseGet(() -> skillRepository.save(
                                    Skill.builder()
                                            .name(normalizedName)
                                            .build()
                            ));
                })
                .collect(Collectors.toSet());
    }

    // ENTITY TO RESPONSE DTO
    private CandidateResponse mapToResponse(Candidate candidate) {

        return CandidateResponse.builder()
                .id(candidate.getId())
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .email(candidate.getEmail())
                .mobileNumber(candidate.getMobileNumber())
                .dateOfBirth(candidate.getDateOfBirth())
                .location(candidate.getLocation())
                .totalExperience(candidate.getTotalExperience())
                .currentCompany(candidate.getCurrentCompany())
                .currentDesignation(candidate.getCurrentDesignation())
                .noticePeriod(candidate.getNoticePeriod())
                .highestQualification(candidate.getHighestQualification())
                .skills(candidate.getSkills()
                        .stream()
                        .map(Skill::getName)
                        .collect(Collectors.toSet()))
                .status(candidate.getStatus())
                .resumeUrl(candidate.getResumeUrl())
                .recruiterNotes(candidate.getRecruiterNotes())
                .createdAt(candidate.getCreatedAt())
                .updatedAt(candidate.getUpdatedAt())
                .build();
    }

    // NORMALIZE EMAIL
    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
