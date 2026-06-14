package com.group.secondmind.dto;

import com.group.secondmind.model.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record ProjectStatusRequest(@NotNull ProjectStatus status) {
}
