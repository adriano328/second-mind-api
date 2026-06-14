package com.group.secondmind.dto;

import com.group.secondmind.model.Appointment;
import com.group.secondmind.model.Category;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        String title,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        String location,
        String meetingUrl,
        Category category
) {
    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getTitle(),
                appointment.getStartsAt(),
                appointment.getEndsAt(),
                appointment.getLocation(),
                appointment.getMeetingUrl(),
                appointment.getCategory()
        );
    }
}
