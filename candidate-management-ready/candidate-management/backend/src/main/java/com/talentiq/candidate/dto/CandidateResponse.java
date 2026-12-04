
package com.talentiq.candidate.dto;

import com.talentiq.candidate.entity.CandidateStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateResponse {

    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private LocalDate dateOfBirth;
    private String location;

    private BigDecimal totalExperience;
    private String currentCompany;
    private String currentDesignation;
    private Integer noticePeriod;
    private String highestQualification;

    private Set<String> skills;

    private CandidateStatus status;
    private String resumeUrl;
    private String recruiterNotes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
