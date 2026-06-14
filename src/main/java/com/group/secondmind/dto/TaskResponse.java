package com.group.secondmind.dto;

import com.group.secondmind.model.Category;
import com.group.secondmind.model.Priority;
import com.group.secondmind.model.TaskItem;
import com.group.secondmind.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        Category category,
        Priority priority,
        TaskStatus status,
        LocalDate dueDate,
        LocalTime dueTime,
        boolean focusEnabled,
        boolean overdue,
        Long projectId,
        String projectName,
        LocalDateTime createdAt
) {
    public static TaskResponse from(TaskItem task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCategory(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.getDueTime(),
                task.isFocusEnabled(),
                task.isOverdue(),
                task.getProject() == null ? null : task.getProject().getId(),
                task.getProject() == null ? null : task.getProject().getName(),
                task.getCreatedAt()
        );
    }
}
