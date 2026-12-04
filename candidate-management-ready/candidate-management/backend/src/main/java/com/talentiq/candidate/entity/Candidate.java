package com.talentiq.candidate.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "candidates",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_candidate_email",
                        columnNames = "email"
                )
        },
        indexes = {
                @Index(name = "idx_candidate_location", columnList = "location"),
                @Index(name = "idx_candidate_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Personal information
    private String firstName;
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String mobileNumber;
    private LocalDate dateOfBirth;
    private String location;

    // Professional information
    private BigDecimal totalExperience;
    private String currentCompany;
    private String currentDesignation;
    private Integer noticePeriod;
    private String highestQualification;

    // Skills relationship
    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "candidate_skills",
            joinColumns = @JoinColumn(name = "candidate_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> skills = new HashSet<>();

    // Recruitment information
    @Enumerated(EnumType.STRING)
    private CandidateStatus status = CandidateStatus.APPLIED;

    private String resumeUrl;

    @Column(length = 2000)
    private String recruiterNotes;

    // Audit information
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}