
package com.talentiq.candidate.repository;

import com.talentiq.candidate.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Find skill by name, ignoring uppercase/lowercase differences
    Optional<Skill> findByNameIgnoreCase(String name);

    // Check whether skill already exists
    boolean existsByNameIgnoreCase(String name);

}
