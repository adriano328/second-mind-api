package com.group.secondmind.repository;

import com.group.secondmind.model.FocusSession;
import com.group.secondmind.model.FocusSessionStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {

    @EntityGraph(attributePaths = "task")
    List<FocusSession> findByOwnerIdAndStartedAtBetweenOrderByStartedAtDesc(
            Long ownerId, Instant start, Instant end);

    @EntityGraph(attributePaths = "task")
    Optional<FocusSession> findWithTaskById(Long id);

    boolean existsByOwnerIdAndStatus(Long ownerId, FocusSessionStatus status);
}
