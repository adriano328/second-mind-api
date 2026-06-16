package com.group.secondmind.controller;

import com.group.secondmind.dto.AlarmForm;
import com.group.secondmind.dto.AlarmResponse;
import com.group.secondmind.dto.TaskForm;
import com.group.secondmind.dto.TaskResponse;
import com.group.secondmind.dto.TaskStatusRequest;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.service.AlarmService;
import com.group.secondmind.service.CurrentUserService;
import com.group.secondmind.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;
    private final AlarmService alarmService;
    private final CurrentUserService currentUserService;

    public TaskController(TaskService taskService, AlarmService alarmService, CurrentUserService currentUserService) {
        this.taskService = taskService;
        this.alarmService = alarmService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<TaskResponse> list(
            @RequestParam(defaultValue = "today") String filter,
            @RequestParam(required = false) Long projectId,
            Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return taskService.findForFilter(owner, filter, projectId).stream().map(TaskResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@Valid @RequestBody TaskForm form, Authentication authentication) {
        return TaskResponse.from(taskService.create(currentUserService.require(authentication), form));
    }

    @GetMapping("/{taskId}/alarms")
    public List<AlarmResponse> alarms(@PathVariable Long taskId, Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return alarmService.listForTask(owner, taskId).stream().map(AlarmResponse::from).toList();
    }

    @PostMapping("/{taskId}/alarms")
    @ResponseStatus(HttpStatus.CREATED)
    public AlarmResponse createAlarm(
            @PathVariable Long taskId,
            @Valid @RequestBody AlarmForm form,
            Authentication authentication) {
        return AlarmResponse.from(alarmService.createForTask(
                currentUserService.require(authentication), taskId, form));
    }

    @PutMapping("/{taskId}")
    public TaskResponse update(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskForm form,
            Authentication authentication) {
        return TaskResponse.from(taskService.update(currentUserService.require(authentication), taskId, form));
    }

    @PatchMapping("/{taskId}/status")
    public TaskResponse changeStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskStatusRequest request,
            Authentication authentication) {
        return TaskResponse.from(taskService.changeStatus(
                currentUserService.require(authentication), taskId, request.status()));
    }

    @PostMapping("/{taskId}/toggle")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void toggle(@PathVariable Long taskId, Authentication authentication) {
        taskService.toggle(currentUserService.require(authentication), taskId);
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long taskId, Authentication authentication) {
        taskService.delete(currentUserService.require(authentication), taskId);
    }
}
