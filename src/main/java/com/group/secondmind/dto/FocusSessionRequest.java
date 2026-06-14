package com.group.secondmind.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FocusSessionRequest(
        @NotNull Long taskId,
        @Min(5) @Max(90) Integer plannedMinutes
) {
}
