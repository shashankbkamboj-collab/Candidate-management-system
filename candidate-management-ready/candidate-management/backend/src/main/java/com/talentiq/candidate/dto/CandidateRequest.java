
package com.talentiq.candidate.dto;

import com.talentiq.candidate.entity.CandidateStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateRequest {

    @NotBlank
    @Size(max = 50)
    private String firstName;

    @NotBlank
    @Size(max = 50)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 150)
    private String email;

    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits")
    private String mobileNumber;

    @Past
    private LocalDate dateOfBirth;

    @NotBlank
    @Size(max = 100)
    private String location;

    @NotNull
    @DecimalMin("0.0")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal totalExperience;

    @Size(max = 150)
    private String currentCompany;

    @Size(max = 150)
    private String currentDesignation;

    @NotNull
    @Min(0)
    @Max(365)
    private Integer noticePeriod;

    @NotBlank
    @Size(max = 100)
    private String highestQualification;

    @NotEmpty
    private Set<@NotBlank @Size(max = 100) String> skills;

    private CandidateStatus status;

    @Size(max = 500)
    private String resumeUrl;

    @Size(max = 2000)
    private String recruiterNotes;
}
