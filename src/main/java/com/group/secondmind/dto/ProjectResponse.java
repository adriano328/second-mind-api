package com.group.secondmind.dto;

import com.group.secondmind.model.Project;
import com.group.secondmind.model.ProjectStatus;

import java.time.LocalDate;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        String color,
        LocalDate deadline,
        ProjectStatus status,
        int progress,
        long completedTasks,
        long totalTasks
) {
    public static ProjectResponse from(Project project, int progress, long completedTasks, long totalTasks) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getColor(),
                project.getDeadline(),
                project.getStatus(),
                progress,
                completedTasks,
                totalTasks
        );
    }
}
