package com.group.secondmind.repository;

import com.group.secondmind.model.TaskItem;
import com.group.secondmind.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<TaskItem, Long> {
    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdOrderByDueDateAscDueTimeAsc(Long ownerId);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndDueDateOrderByPriorityDescDueTimeAsc(Long ownerId, LocalDate dueDate);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndDueDateBetweenOrderByDueDateAscDueTimeAsc(Long ownerId, LocalDate start, LocalDate end);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndDueDateBeforeAndStatusNotOrderByDueDateAsc(Long ownerId, LocalDate date, TaskStatus status);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndProjectIdOrderByDueDateAscDueTimeAsc(Long ownerId, Long projectId);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndProjectIdAndDueDateOrderByPriorityDescDueTimeAsc(Long ownerId, Long projectId, LocalDate dueDate);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndProjectIdAndDueDateBetweenOrderByDueDateAscDueTimeAsc(
            Long ownerId, Long projectId, LocalDate start, LocalDate end);

    @EntityGraph(attributePaths = "project")
    List<TaskItem> findByOwnerIdAndProjectIdAndDueDateBeforeAndStatusNotOrderByDueDateAsc(
            Long ownerId, Long projectId, LocalDate date, TaskStatus status);

    @EntityGraph(attributePaths = "project")
    Optional<TaskItem> findWithProjectById(Long id);

    long countByOwnerIdAndStatusNot(Long ownerId, TaskStatus status);
    long countByOwnerIdAndDueDateAndStatusNot(Long ownerId, LocalDate date, TaskStatus status);
    long countByProjectId(Long projectId);
    long countByProjectIdAndStatus(Long projectId, TaskStatus status);
}
