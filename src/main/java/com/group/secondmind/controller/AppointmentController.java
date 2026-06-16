package com.group.secondmind.controller;

import com.group.secondmind.dto.AlarmForm;
import com.group.secondmind.dto.AlarmResponse;
import com.group.secondmind.dto.AppointmentForm;
import com.group.secondmind.dto.AppointmentResponse;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.service.AlarmService;
import com.group.secondmind.service.AppointmentService;
import com.group.secondmind.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AlarmService alarmService;
    private final CurrentUserService currentUserService;

    public AppointmentController(AppointmentService appointmentService,
                                 AlarmService alarmService,
                                 CurrentUserService currentUserService) {
        this.appointmentService = appointmentService;
        this.alarmService = alarmService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<AppointmentResponse> list(
            @RequestParam(defaultValue = "day") String view,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        LocalDate selectedDate = date == null ? LocalDate.now() : date;
        return appointmentService.list(owner, view, selectedDate).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(
            @Valid @RequestBody AppointmentForm form,
            Authentication authentication) {
        return AppointmentResponse.from(
                appointmentService.create(currentUserService.require(authentication), form));
    }

    @GetMapping("/{appointmentId}/alarms")
    public List<AlarmResponse> alarms(@PathVariable Long appointmentId, Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return alarmService.listForAppointment(owner, appointmentId).stream().map(AlarmResponse::from).toList();
    }

    @PostMapping("/{appointmentId}/alarms")
    @ResponseStatus(HttpStatus.CREATED)
    public AlarmResponse createAlarm(
            @PathVariable Long appointmentId,
            @Valid @RequestBody AlarmForm form,
            Authentication authentication) {
        return AlarmResponse.from(alarmService.createForAppointment(
                currentUserService.require(authentication), appointmentId, form));
    }

    @PutMapping("/{appointmentId}")
    public AppointmentResponse update(
            @PathVariable Long appointmentId,
            @Valid @RequestBody AppointmentForm form,
            Authentication authentication) {
        return AppointmentResponse.from(
                appointmentService.update(currentUserService.require(authentication), appointmentId, form));
    }

    @DeleteMapping("/{appointmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long appointmentId, Authentication authentication) {
        appointmentService.delete(currentUserService.require(authentication), appointmentId);
    }
}
