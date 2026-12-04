
package com.talentiq.candidate.service;

import com.talentiq.candidate.dto.CandidateRequest;
import com.talentiq.candidate.dto.CandidateResponse;
import com.talentiq.candidate.entity.CandidateStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.List;

public interface CandidateService {

    CandidateResponse createCandidate(CandidateRequest request);

    List<CandidateResponse> getAllCandidates();

    CandidateResponse getCandidateById(Long id);

    CandidateResponse updateCandidate(Long id, CandidateRequest request);

    void deleteCandidate(Long id);

    Page<CandidateResponse> searchCandidates(String keyword, Pageable pageable);

    Page<CandidateResponse> filterCandidates(
            String location,
            String skill,
            BigDecimal minExperience,
            BigDecimal maxExperience,
            CandidateStatus status,
            Integer maxNoticePeriod,
            Pageable pageable
    );
    Page<CandidateResponse> getAllCandidates(Pageable pageable);
}
