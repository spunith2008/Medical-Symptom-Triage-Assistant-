package com.clinic.triage.repository;

import com.clinic.triage.model.entity.SymptomSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SymptomSummaryRepository extends JpaRepository<SymptomSummary, Long> {

    Optional<SymptomSummary> findBySessionId(Long sessionId);

    Optional<SymptomSummary> findBySessionSessionUuid(String sessionUuid);

    long countByNurseReviewStatus(String reviewStatus);

    List<SymptomSummary> findByNurseReviewStatusOrderByCreatedAtDesc(String reviewStatus);
}
