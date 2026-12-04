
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceImplTest {

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    private Candidate candidate;
    private CandidateRequest candidateRequest;

    @BeforeEach
    void setUp() {

        Skill javaSkill = Skill.builder()
                .id(1L)
                .name("java")
                .build();

        candidate = Candidate.builder()
                .id(1L)
                .firstName("Rahul")
                .lastName("Sharma")
                .email("rahul@gmail.com")
                .mobileNumber("9876543210")
                .dateOfBirth(LocalDate.of(1998, 5, 15))
                .location("Noida")
                .totalExperience(new BigDecimal("4.00"))
                .currentCompany("Accenture")
                .currentDesignation("Java Developer")
                .noticePeriod(30)
                .highestQualification("B.Tech")
                .skills(Set.of(javaSkill))
                .status(CandidateStatus.SHORTLISTED)
                .recruiterNotes("Good candidate")
                .build();

        candidateRequest = CandidateRequest.builder()
                .firstName("Rahul")
                .lastName("Sharma")
                .email("rahul@gmail.com")
                .mobileNumber("9876543210")
                .dateOfBirth(LocalDate.of(1998, 5, 15))
                .location("Noida")
                .totalExperience(new BigDecimal("4.00"))
                .currentCompany("Accenture")
                .currentDesignation("Java Developer")
                .noticePeriod(30)
                .highestQualification("B.Tech")
                .skills(Set.of("Java"))
                .status(CandidateStatus.SHORTLISTED)
                .recruiterNotes("Good candidate")
                .build();
    }

    // TEST 1: Create candidate successfully
    @Test
    void createCandidate_shouldReturnCandidateResponse() {

        when(candidateRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);

        when(skillRepository.findByNameIgnoreCase("java"))
                .thenReturn(Optional.of(
                        Skill.builder().id(1L).name("java").build()
                ));

        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CandidateResponse response =
                candidateService.createCandidate(candidateRequest);

        assertNotNull(response);
        assertEquals("Rahul", response.getFirstName());
        assertEquals("rahul@gmail.com", response.getEmail());
        assertEquals("Noida", response.getLocation());

        verify(candidateRepository, times(1))
                .save(any(Candidate.class));
    }

    // TEST 2: Duplicate email should throw exception
    @Test
    void createCandidate_duplicateEmail_shouldThrowException() {

        when(candidateRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> candidateService.createCandidate(candidateRequest)
        );

        verify(candidateRepository, never())
                .save(any(Candidate.class));
    }

    // TEST 3: Get all candidates
    @Test
    void getAllCandidates_shouldReturnCandidateList() {

        when(candidateRepository.findAll())
                .thenReturn(List.of(candidate));

        List<CandidateResponse> response =
                candidateService.getAllCandidates();

        assertEquals(1, response.size());
        assertEquals("Rahul", response.get(0).getFirstName());
        assertEquals("rahul@gmail.com", response.get(0).getEmail());
    }

    // TEST 4: Get candidate by ID
    @Test
    void getCandidateById_shouldReturnCandidate() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        CandidateResponse response =
                candidateService.getCandidateById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Rahul", response.getFirstName());
    }

    // TEST 5: Candidate not found
    @Test
    void getCandidateById_notFound_shouldThrowException() {

        when(candidateRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> candidateService.getCandidateById(99L)
        );
    }

    // TEST 6: Update candidate
    @Test
    void updateCandidate_shouldUpdateCandidate() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.findByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(Optional.of(candidate));

        when(skillRepository.findByNameIgnoreCase("java"))
                .thenReturn(Optional.of(
                        Skill.builder().id(1L).name("java").build()
                ));

        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        candidateRequest.setLocation("Gurugram");

        CandidateResponse response =
                candidateService.updateCandidate(1L, candidateRequest);

        assertEquals("Gurugram", response.getLocation());

        verify(candidateRepository, times(1))
                .save(candidate);
    }

    // TEST 7: Update candidate with duplicate email
    @Test
    void updateCandidate_duplicateEmail_shouldThrowException() {

        Candidate anotherCandidate = Candidate.builder()
                .id(2L)
                .email("rahul@gmail.com")
                .build();

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.findByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(Optional.of(anotherCandidate));

        assertThrows(
                DuplicateResourceException.class,
                () -> candidateService.updateCandidate(1L, candidateRequest)
        );
    }
    @Test
    void getAllCandidatesPaginated_shouldReturnCandidatePage() {

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate));

        when(candidateRepository.findAll(any(PageRequest.class)))
                .thenReturn(candidatePage);

        Page<CandidateResponse> response =
                candidateService.getAllCandidates(PageRequest.of(0, 10));

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Rahul",
                response.getContent().get(0).getFirstName());
        assertEquals(1, response.getTotalElements());
    }
    @Test
    void createCandidate_newSkill_shouldSaveSkill() {

        when(candidateRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);

        when(skillRepository.findByNameIgnoreCase("java"))
                .thenReturn(Optional.empty());

        when(skillRepository.save(any(Skill.class)))
                .thenAnswer(invocation -> {
                    Skill skill = invocation.getArgument(0);
                    skill.setId(10L);
                    return skill;
                });

        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CandidateResponse response =
                candidateService.createCandidate(candidateRequest);

        assertNotNull(response);

        verify(skillRepository, times(1))
                .save(any(Skill.class));

        assertTrue(response.getSkills().contains("java"));
    }
    @Test
    void updateCandidate_nullStatus_shouldKeepExistingStatus() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.findByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(Optional.of(candidate));

        when(skillRepository.findByNameIgnoreCase("java"))
                .thenReturn(Optional.of(
                        Skill.builder().id(1L).name("java").build()
                ));

        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        candidateRequest.setStatus(null);

        CandidateResponse response =
                candidateService.updateCandidate(1L, candidateRequest);

        assertEquals(
                CandidateStatus.SHORTLISTED,
                response.getStatus()
        );
    }
    @Test
    void createCandidate_nullSkills_shouldReturnEmptySkills() {

        candidateRequest.setSkills(null);

        when(candidateRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);

        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CandidateResponse response =
                candidateService.createCandidate(candidateRequest);

        assertNotNull(response);
        assertTrue(response.getSkills().isEmpty());

        verify(skillRepository, never())
                .save(any(Skill.class));
    }
    @Test
    void filterCandidates_blankOptionalParameters_shouldNormalizeToNull() {

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate));

        when(candidateRepository.filterCandidates(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(PageRequest.class)
        )).thenReturn(candidatePage);

        Page<CandidateResponse> response =
                candidateService.filterCandidates(
                        " ",
                        " ",
                        null,
                        null,
                        null,
                        null,
                        PageRequest.of(0, 10)
                );

        assertEquals(1, response.getContent().size());

        verify(candidateRepository).filterCandidates(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(PageRequest.class)
        );
    }

    @Test
    void createCandidate_nullStatus_shouldUseAppliedStatus() {

        candidateRequest.setStatus(null);

        when(candidateRepository.existsByEmailIgnoreCase("rahul@gmail.com"))
                .thenReturn(false);

        when(skillRepository.findByNameIgnoreCase("java"))
                .thenReturn(Optional.of(
                        Skill.builder().id(1L).name("java").build()
                ));

        when(candidateRepository.save(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CandidateResponse response =
                candidateService.createCandidate(candidateRequest);

        assertEquals(CandidateStatus.APPLIED, response.getStatus());
    }

    // TEST 8: Delete candidate
    @Test
    void deleteCandidate_shouldDeleteCandidate() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        candidateService.deleteCandidate(1L);

        verify(candidateRepository, times(1))
                .delete(candidate);
    }

    // TEST 9: Search candidates
    @Test
    void searchCandidates_shouldReturnMatchingCandidates() {

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate));

        when(candidateRepository.searchCandidates(
                eq("Rahul"), any(PageRequest.class)))
                .thenReturn(candidatePage);

        var response = candidateService.searchCandidates(
                "Rahul", PageRequest.of(0, 10));

        assertEquals(1, response.getContent().size());
        assertEquals("Rahul",
                response.getContent().get(0).getFirstName());
    }

    // TEST 10: Empty search keyword
    @Test
    void searchCandidates_emptyKeyword_shouldThrowException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> candidateService.searchCandidates(
                        " ", PageRequest.of(0, 10))
        );

        verify(candidateRepository, never())
                .searchCandidates(anyString(), any(PageRequest.class));
    }

    // TEST 11: Filter candidates
    @Test
    void filterCandidates_shouldReturnFilteredCandidates() {

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate));

        when(candidateRepository.filterCandidates(
                eq("Noida"),
                eq("java"),
                any(),
                any(),
                eq(CandidateStatus.SHORTLISTED),
                eq(30),
                any(PageRequest.class)
        )).thenReturn(candidatePage);

        var response = candidateService.filterCandidates(
                "Noida",
                "Java",
                new BigDecimal("2"),
                new BigDecimal("5"),
                CandidateStatus.SHORTLISTED,
                30,
                PageRequest.of(0, 10)
        );

        assertEquals(1, response.getContent().size());
        assertEquals("Rahul",
                response.getContent().get(0).getFirstName());
    }

    // TEST 12: Invalid experience range
    @Test
    void filterCandidates_invalidExperience_shouldThrowException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> candidateService.filterCandidates(
                        "Noida",
                        "Java",
                        new BigDecimal("5"),
                        new BigDecimal("2"),
                        null,
                        null,
                        PageRequest.of(0, 10)
                )
        );

        verify(candidateRepository, never()).filterCandidates(
                any(), any(), any(), any(), any(), any(), any()
        );
    }
}
