package com.group.secondmind.service;

import com.group.secondmind.dto.AppointmentForm;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.Appointment;
import com.group.secondmind.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public Appointment create(AppUser owner, AppointmentForm form) {
        validateRange(form);
        return appointmentRepository.save(new Appointment(
                owner,
                form.getTitle().trim(),
                form.getStartsAt(),
                form.getEndsAt(),
                form.getLocation(),
                form.getMeetingUrl(),
                form.getCategory()
        ));
    }

    @Transactional
    public Appointment update(AppUser owner, Long appointmentId, AppointmentForm form) {
        validateRange(form);
        Appointment appointment = ownedAppointment(owner, appointmentId);
        appointment.update(
                form.getTitle().trim(),
                form.getStartsAt(),
                form.getEndsAt(),
                form.getLocation(),
                form.getMeetingUrl(),
                form.getCategory()
        );
        return appointment;
    }

    @Transactional
    public void delete(AppUser owner, Long appointmentId) {
        appointmentRepository.delete(ownedAppointment(owner, appointmentId));
    }

    @Transactional(readOnly = true)
    public List<Appointment> list(AppUser owner, String view, LocalDate selectedDate) {
        LocalDate startDate;
        LocalDate endDate;
        switch (view.toLowerCase()) {
            case "month" -> {
                startDate = selectedDate.with(TemporalAdjusters.firstDayOfMonth());
                endDate = selectedDate.with(TemporalAdjusters.lastDayOfMonth());
            }
            case "week" -> {
                startDate = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                endDate = startDate.plusDays(6);
            }
            default -> {
                startDate = selectedDate;
                endDate = selectedDate;
            }
        }
        return appointmentRepository.findByOwnerIdAndStartsAtBetweenOrderByStartsAtAsc(
                owner.getId(),
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay().minusNanos(1)
        );
    }

    private void validateRange(AppointmentForm form) {
        if (!form.getEndsAt().isAfter(form.getStartsAt())) {
            throw new IllegalArgumentException("O término deve ser posterior ao início.");
        }
    }

    private Appointment ownedAppointment(AppUser owner, Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Compromisso não encontrado"));
        if (!appointment.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Compromisso não pertence ao usuário");
        }
        return appointment;
    }
}
