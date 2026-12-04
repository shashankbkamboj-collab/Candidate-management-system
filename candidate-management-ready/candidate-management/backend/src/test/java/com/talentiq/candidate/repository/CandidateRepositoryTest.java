
package com.talentiq.candidate.repository;

import com.talentiq.candidate.entity.Candidate;
import com.talentiq.candidate.entity.CandidateStatus;
import com.talentiq.candidate.entity.Skill;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CandidateRepositoryTest {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private SkillRepository skillRepository;

    // Helper method to create test candidate
    private Candidate createTestCandidate() {

        Skill javaSkill = skillRepository.save(
                Skill.builder()
                        .name("repository-java")
                        .build()
        );

        Candidate candidate = Candidate.builder()
                .firstName("RepositoryTest")
                .lastName("Candidate")
                .email("repository.test@gmail.com")
                .mobileNumber("9876543210")
                .location("Noida")
                .totalExperience(new BigDecimal("4.00"))
                .currentCompany("Test Company")
                .currentDesignation("Java Developer")
                .noticePeriod(30)
                .highestQualification("B.Tech")
                .skills(Set.of(javaSkill))
                .status(CandidateStatus.SHORTLISTED)
                .recruiterNotes("Repository testing")
                .build();

        return candidateRepository.saveAndFlush(candidate);
    }

    // TEST 1: Find candidate by email
    @Test
    void findByEmailIgnoreCase_shouldReturnCandidate() {

        createTestCandidate();

        var result = candidateRepository.findByEmailIgnoreCase(
                "REPOSITORY.TEST@GMAIL.COM"
        );

        assertTrue(result.isPresent());
        assertEquals(
                "RepositoryTest",
                result.get().getFirstName()
        );
    }

    // TEST 2: Check whether email exists
    @Test
    void existsByEmailIgnoreCase_shouldReturnTrue() {

        createTestCandidate();

        boolean exists = candidateRepository.existsByEmailIgnoreCase(
                "repository.test@gmail.com"
        );

        assertTrue(exists);
    }

    // TEST 3: Search candidates with pagination
    @Test
    void searchCandidates_shouldReturnMatchingCandidates() {

        createTestCandidate();

        Page<Candidate> result =
                candidateRepository.searchCandidates(
                        "RepositoryTest",
                        PageRequest.of(0, 10)
                );

        assertFalse(result.isEmpty());
        assertEquals(
                "RepositoryTest",
                result.getContent().get(0).getFirstName()
        );

        assertEquals(1, result.getTotalElements());
    }

    // TEST 4: Filter candidates by location and skill
    @Test
    void filterCandidates_shouldReturnMatchingCandidates() {

        createTestCandidate();

        Page<Candidate> result =
                candidateRepository.filterCandidates(
                        "Noida",
                        "repository-java",
                        new BigDecimal("2"),
                        new BigDecimal("5"),
                        CandidateStatus.SHORTLISTED,
                        30,
                        PageRequest.of(0, 10)
                );

        assertFalse(result.isEmpty());

        Candidate found = result.getContent().get(0);

        assertEquals("Noida", found.getLocation());
        assertEquals(
                CandidateStatus.SHORTLISTED,
                found.getStatus()
        );

        assertEquals(1, result.getTotalElements());
    }

    // TEST 5: Verify pagination
    @Test
    void searchCandidates_shouldRespectPageSize() {

        for (int i = 1; i <= 3; i++) {

            Candidate candidate = Candidate.builder()
                    .firstName("PageTest")
                    .lastName("Candidate" + i)
                    .email("pagetest" + i + "@gmail.com")
                    .mobileNumber("987654321" + i)
                    .location("Noida")
                    .totalExperience(new BigDecimal("3.00"))
                    .noticePeriod(30)
                    .highestQualification("B.Tech")
                    .status(CandidateStatus.APPLIED)
                    .build();

            candidateRepository.save(candidate);
        }

        candidateRepository.flush();

        Page<Candidate> result =
                candidateRepository.searchCandidates(
                        "PageTest",
                        PageRequest.of(0, 2)
                );

        assertEquals(2, result.getContent().size());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }
}
