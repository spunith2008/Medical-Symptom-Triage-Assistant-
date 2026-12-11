package com.clinic.triage.repository;

import com.clinic.triage.model.entity.ChatSession;
import com.clinic.triage.model.enums.SessionStatus;
import com.clinic.triage.model.enums.TriagePriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    Optional<ChatSession> findBySessionUuid(String sessionUuid);

    List<ChatSession> findAllByOrderByCreatedAtDesc();

    List<ChatSession> findByStatusOrderByCreatedAtDesc(SessionStatus status);

    List<ChatSession> findByTriagePriorityOrderByCreatedAtDesc(TriagePriority priority);

    long countByStatus(SessionStatus status);

    long countByEmergencyFlagTrue();

    @Query("SELECT s FROM ChatSession s LEFT JOIN s.summary sum " +
           "WHERE (:status IS NULL OR s.status = :status) " +
           "AND (:priority IS NULL OR s.triagePriority = :priority) " +
           "AND (:reviewStatus IS NULL OR (sum IS NOT NULL AND sum.nurseReviewStatus = :reviewStatus)) " +
           "AND (:keyword IS NULL OR LOWER(s.patientName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(s.sessionUuid) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR (sum IS NOT NULL AND LOWER(sum.primarySymptoms) LIKE LOWER(CONCAT('%', :keyword, '%')))) " +
           "ORDER BY s.emergencyFlag DESC, s.createdAt DESC")
    List<ChatSession> filterSessions(
            @Param("status") SessionStatus status,
            @Param("priority") TriagePriority priority,
            @Param("reviewStatus") String reviewStatus,
            @Param("keyword") String keyword
    );
}
