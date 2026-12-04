
package com.talentiq.candidate.controller;

import tools.jackson.databind.ObjectMapper;
import com.talentiq.candidate.dto.CandidateRequest;
import com.talentiq.candidate.dto.CandidateResponse;
import com.talentiq.candidate.entity.CandidateStatus;
import com.talentiq.candidate.exception.DuplicateResourceException;
import com.talentiq.candidate.exception.ResourceNotFoundException;
import com.talentiq.candidate.service.CandidateService;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.reset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CandidateController.class)
@Import(CandidateControllerTest.MockConfig.class)

class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void resetMocks() {
        reset(candidateService);
    }

    @TestConfiguration
    static class MockConfig {

        @Bean
        CandidateService candidateService() {
            return mock(CandidateService.class);
        }
    }

    private CandidateRequest validRequest() {

        return CandidateRequest.builder()
                .firstName("Rahul")
                .lastName("Sharma")
                .email("rahul.controller@gmail.com")
                .mobileNumber("9876543210")
                .dateOfBirth(LocalDate.of(1998, 5, 15))
                .location("Noida")
                .totalExperience(new BigDecimal("4.00"))
                .currentCompany("Accenture")
                .currentDesignation("Java Developer")
                .noticePeriod(30)
                .highestQualification("B.Tech")
                .skills(Set.of("Java", "Spring Boot"))
                .status(CandidateStatus.SHORTLISTED)
                .recruiterNotes("Controller testing")
                .build();
    }

    private CandidateResponse validResponse() {

        return CandidateResponse.builder()
                .id(1L)
                .firstName("Rahul")
                .lastName("Sharma")
                .email("rahul.controller@gmail.com")
                .mobileNumber("9876543210")
                .location("Noida")
                .totalExperience(new BigDecimal("4.00"))
                .noticePeriod(30)
                .highestQualification("B.Tech")
                .skills(Set.of("java", "spring boot"))
                .status(CandidateStatus.SHORTLISTED)
                .build();
    }

    // TEST 1: Create candidate
    @Test
    void createCandidate_shouldReturn201() throws Exception {

        when(candidateService.createCandidate(any(CandidateRequest.class)))
                .thenReturn(validResponse());

        mockMvc.perform(post("/candidate/controller/createCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Rahul"));
    }

    // TEST 2: Get all candidates
    @Test
    void getAllCandidates_shouldReturn200() throws Exception {

        when(candidateService.getAllCandidates())
                .thenReturn(List.of(validResponse()));

        mockMvc.perform(get("/candidate/controller/getAllCandidates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Rahul"));
    }

    // TEST 3: Get candidate by ID
    @Test
    void getCandidateById_shouldReturn200() throws Exception {

        when(candidateService.getCandidateById(1L))
                .thenReturn(validResponse());

        mockMvc.perform(get(
                        "/candidate/controller/getCandidateById/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    // TEST 4: Candidate not found
    @Test
    void getCandidateById_notFound_shouldReturn404() throws Exception {

        when(candidateService.getCandidateById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "Candidate not found with ID: 99"));

        mockMvc.perform(get(
                        "/candidate/controller/getCandidateById/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // TEST 5: Invalid email
    @Test
    void createCandidate_invalidEmail_shouldReturn400() throws Exception {

        CandidateRequest request = validRequest();
        request.setEmail("invalid-email");

        mockMvc.perform(post("/candidate/controller/createCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verify(candidateService, never())
                .createCandidate(any(CandidateRequest.class));
    }

    // TEST 6: Duplicate email
    @Test
    void createCandidate_duplicateEmail_shouldReturn409() throws Exception {

        when(candidateService.createCandidate(any(CandidateRequest.class)))
                .thenThrow(new DuplicateResourceException(
                        "Candidate email already exists"));

        mockMvc.perform(post("/candidate/controller/createCandidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    // TEST 7: Update candidate
    @Test
    void updateCandidate_shouldReturn200() throws Exception {

        when(candidateService.updateCandidate(
                eq(1L), any(CandidateRequest.class)))
                .thenReturn(validResponse());

        mockMvc.perform(put(
                        "/candidate/controller/updateCandidate/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Rahul"));
    }

    // TEST 8: Delete candidate
    @Test
    void deleteCandidate_shouldReturn204() throws Exception {

        doNothing().when(candidateService).deleteCandidate(1L);

        mockMvc.perform(delete(
                        "/candidate/controller/deleteCandidate/1"))
                .andExpect(status().isNoContent());

        verify(candidateService).deleteCandidate(1L);
    }

    // TEST 9: Search candidates
    @Test
    void searchCandidates_shouldReturn200() throws Exception {

        when(candidateService.searchCandidates(
                eq("Rahul"), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(validResponse())));

        mockMvc.perform(get(
                        "/candidate/controller/searchCandidates")
                        .param("keyword", "Rahul")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("Rahul"));
    }

    // TEST 10: Filter candidates
    @Test
    void filterCandidates_shouldReturn200() throws Exception {

        when(candidateService.filterCandidates(
                eq("Noida"),
                eq("Java"),
                any(),
                any(),
                eq(CandidateStatus.SHORTLISTED),
                eq(30),
                any()
        )).thenReturn(new org.springframework.data.domain.PageImpl<>(
                List.of(validResponse())));

        mockMvc.perform(get(
                        "/candidate/controller/filterCandidates")
                        .param("location", "Noida")
                        .param("skill", "Java")
                        .param("status", "SHORTLISTED")
                        .param("maxNoticePeriod", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].location").value("Noida"));
    }
}
