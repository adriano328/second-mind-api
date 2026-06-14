package com.group.secondmind.dto;

import com.group.secondmind.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(@NotNull TaskStatus status) {
}
