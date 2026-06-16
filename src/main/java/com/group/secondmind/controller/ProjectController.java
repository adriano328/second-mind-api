package com.group.secondmind.controller;

import com.group.secondmind.dto.AlarmForm;
import com.group.secondmind.dto.AlarmResponse;
import com.group.secondmind.dto.ProjectForm;
import com.group.secondmind.dto.ProjectResponse;
import com.group.secondmind.dto.ProjectStatusRequest;
import com.group.secondmind.dto.TaskResponse;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.Project;
import com.group.secondmind.model.ProjectStatus;
import com.group.secondmind.service.AlarmService;
import com.group.secondmind.service.CurrentUserService;
import com.group.secondmind.service.ProjectService;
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
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;
    private final AlarmService alarmService;
    private final CurrentUserService currentUserService;

    public ProjectController(ProjectService projectService, TaskService taskService,
                             AlarmService alarmService, CurrentUserService currentUserService) {
        this.projectService = projectService;
        this.taskService = taskService;
        this.alarmService = alarmService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<ProjectResponse> list(
            @RequestParam(defaultValue = "ACTIVE") ProjectStatus status,
            Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return projectService.list(owner, status).stream().map(this::response).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectForm form, Authentication authentication) {
        return response(projectService.create(currentUserService.require(authentication), form));
    }

    @GetMapping("/{projectId}/tasks")
    public List<TaskResponse> tasks(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "all") String filter,
            Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return taskService.findForFilter(owner, filter, projectId).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{projectId}/alarms")
    public List<AlarmResponse> alarms(@PathVariable Long projectId, Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return alarmService.listForProject(owner, projectId).stream().map(AlarmResponse::from).toList();
    }

    @PostMapping("/{projectId}/alarms")
    @ResponseStatus(HttpStatus.CREATED)
    public AlarmResponse createAlarm(
            @PathVariable Long projectId,
            @Valid @RequestBody AlarmForm form,
            Authentication authentication) {
        return AlarmResponse.from(alarmService.createForProject(
                currentUserService.require(authentication), projectId, form));
    }

    @PutMapping("/{projectId}")
    public ProjectResponse update(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectForm form,
            Authentication authentication) {
        return response(projectService.update(currentUserService.require(authentication), projectId, form));
    }

    @PatchMapping("/{projectId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectStatusRequest request,
            Authentication authentication) {
        projectService.changeStatus(currentUserService.require(authentication), projectId, request.status());
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long projectId, Authentication authentication) {
        projectService.delete(currentUserService.require(authentication), projectId);
    }

    private ProjectResponse response(Project project) {
        return ProjectResponse.from(
                project,
                projectService.progress(project),
                projectService.completedTasks(project),
                projectService.totalTasks(project)
        );
    }
}
