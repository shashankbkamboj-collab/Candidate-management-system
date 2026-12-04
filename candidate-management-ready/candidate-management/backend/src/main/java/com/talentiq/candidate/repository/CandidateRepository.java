
package com.talentiq.candidate.repository;

import com.talentiq.candidate.entity.Candidate;
import com.talentiq.candidate.entity.CandidateStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Candidate> findByEmailIgnoreCase(String email);

    // SEARCH CANDIDATES WITH PAGINATION
    @Query("""
            SELECT c FROM Candidate c
            WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(c.mobileNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Candidate> searchCandidates(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // FILTER CANDIDATES WITH PAGINATION
    @Query(
            value = """
                    SELECT DISTINCT c FROM Candidate c
                    LEFT JOIN c.skills s
                    WHERE (CAST(:location AS string) IS NULL OR
                           LOWER(c.location) LIKE LOWER(CONCAT('%', CAST(:location AS string), '%')))
                      AND (CAST(:skill AS string) IS NULL OR
                           s.name = :skill)
                      AND (:minExperience IS NULL OR
                           c.totalExperience >= :minExperience)
                      AND (:maxExperience IS NULL OR
                           c.totalExperience <= :maxExperience)
                      AND (:status IS NULL OR
                           c.status = :status)
                      AND (:maxNoticePeriod IS NULL OR
                           c.noticePeriod <= :maxNoticePeriod)
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT c) FROM Candidate c
                    LEFT JOIN c.skills s
                    WHERE (CAST(:location AS string) IS NULL OR
                           LOWER(c.location) LIKE LOWER(CONCAT('%', CAST(:location AS string), '%')))
                      AND (CAST(:skill AS string) IS NULL OR
                           s.name = :skill)
                      AND (:minExperience IS NULL OR
                           c.totalExperience >= :minExperience)
                      AND (:maxExperience IS NULL OR
                           c.totalExperience <= :maxExperience)
                      AND (:status IS NULL OR
                           c.status = :status)
                      AND (:maxNoticePeriod IS NULL OR
                           c.noticePeriod <= :maxNoticePeriod)
                    """
    )
    Page<Candidate> filterCandidates(
            @Param("location") String location,
            @Param("skill") String skill,
            @Param("minExperience") BigDecimal minExperience,
            @Param("maxExperience") BigDecimal maxExperience,
            @Param("status") CandidateStatus status,
            @Param("maxNoticePeriod") Integer maxNoticePeriod,
            Pageable pageable
    );
}
