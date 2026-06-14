package com.group.secondmind.repository;

import com.group.secondmind.model.Project;
import com.group.secondmind.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwnerIdOrderByDeadlineAsc(Long ownerId);
    List<Project> findByOwnerIdAndStatusOrderByDeadlineAsc(Long ownerId, ProjectStatus status);
    long countByOwnerIdAndStatus(Long ownerId, ProjectStatus status);
}
