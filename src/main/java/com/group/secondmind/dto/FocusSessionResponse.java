package com.group.secondmind.dto;

import com.group.secondmind.model.FocusSession;
import com.group.secondmind.model.FocusSessionStatus;

import java.time.Instant;

public record FocusSessionResponse(
        Long id,
        Long taskId,
        String taskTitle,
        int plannedMinutes,
        Instant startedAt,
        Instant endedAt,
        FocusSessionStatus status
) {
    public static FocusSessionResponse from(FocusSession session) {
        return new FocusSessionResponse(
                session.getId(),
                session.getTask().getId(),
                session.getTask().getTitle(),
                session.getPlannedMinutes(),
                session.getStartedAt(),
                session.getEndedAt(),
                session.getStatus()
        );
    }
}
