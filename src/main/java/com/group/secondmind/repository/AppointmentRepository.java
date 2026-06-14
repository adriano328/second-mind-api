package com.group.secondmind.repository;

import com.group.secondmind.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByOwnerIdAndStartsAtBetweenOrderByStartsAtAsc(Long ownerId, LocalDateTime start, LocalDateTime end);
    long countByOwnerIdAndStartsAtBetween(Long ownerId, LocalDateTime start, LocalDateTime end);
}
