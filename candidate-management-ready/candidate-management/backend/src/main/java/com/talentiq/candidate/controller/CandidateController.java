
package com.talentiq.candidate.controller;

import com.talentiq.candidate.dto.CandidateRequest;
import com.talentiq.candidate.dto.CandidateResponse;
import com.talentiq.candidate.service.CandidateService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.talentiq.candidate.entity.CandidateStatus;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    // CREATE CANDIDATE
    @RequestMapping(
            value = "/candidate/controller/createCandidate",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateResponse> createCandidate(
            @Valid @RequestBody CandidateRequest request) {

        CandidateResponse response = candidateService.createCandidate(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET ALL CANDIDATES
    @RequestMapping(
            value = "/candidate/controller/getAllCandidates",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<CandidateResponse>> getAllCandidates() {

        List<CandidateResponse> candidates = candidateService.getAllCandidates();

        return new ResponseEntity<>(candidates, HttpStatus.OK);
    }

    // GET CANDIDATE BY ID
    @RequestMapping(
            value = "/candidate/controller/getCandidateById/{id}",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateResponse> getCandidateById(
            @PathVariable("id") Long id) {

        CandidateResponse response = candidateService.getCandidateById(id);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // UPDATE CANDIDATE
    @RequestMapping(
            value = "/candidate/controller/updateCandidate/{id}",
            method = RequestMethod.PUT,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateResponse> updateCandidate(
            @PathVariable("id") Long id,
            @Valid @RequestBody CandidateRequest request) {

        CandidateResponse response = candidateService.updateCandidate(id, request);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // DELETE CANDIDATE
    @RequestMapping(
            value = "/candidate/controller/deleteCandidate/{id}",
            method = RequestMethod.DELETE
    )
    public ResponseEntity<Void> deleteCandidate(
            @PathVariable("id") Long id) {

        candidateService.deleteCandidate(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    // SEARCH CANDIDATES
    @RequestMapping(
            value = "/candidate/controller/searchCandidates",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Page<CandidateResponse>> searchCandidates(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CandidateResponse> candidates =
                candidateService.searchCandidates(keyword, pageable);

        return new ResponseEntity<>(candidates, HttpStatus.OK);
    }


    // FILTER CANDIDATES
    @RequestMapping(
            value = "/candidate/controller/filterCandidates",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Page<CandidateResponse>> filterCandidates(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) BigDecimal minExperience,
            @RequestParam(required = false) BigDecimal maxExperience,
            @RequestParam(required = false) CandidateStatus status,
            @RequestParam(required = false) Integer maxNoticePeriod,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CandidateResponse> candidates = candidateService.filterCandidates(
                location,
                skill,
                minExperience,
                maxExperience,
                status,
                maxNoticePeriod,
                pageable
        );

        return new ResponseEntity<>(candidates, HttpStatus.OK);
    }
    @RequestMapping(
            value = "/candidate/controller/getAllCandidatesPaginated",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Page<CandidateResponse>> getAllCandidatesPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CandidateResponse> candidates =
                candidateService.getAllCandidates(pageable);

        return new ResponseEntity<>(candidates, HttpStatus.OK);
    }


}
