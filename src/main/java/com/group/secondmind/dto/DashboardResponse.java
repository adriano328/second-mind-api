package com.group.secondmind.dto;

import java.util.List;

public record DashboardResponse(
        Summary summary,
        List<TaskResponse> priorities,
        List<AppointmentResponse> upcomingAppointments,
        List<ProjectResponse> activeProjects
) {
    public record Summary(long pendingTasks, long tasksToday, long appointmentsToday, long activeProjects) {
    }
}
