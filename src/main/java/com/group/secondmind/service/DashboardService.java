package com.group.secondmind.service;

import com.group.secondmind.dto.AppointmentResponse;
import com.group.secondmind.dto.DashboardResponse;
import com.group.secondmind.dto.ProjectResponse;
import com.group.secondmind.dto.TaskResponse;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.Project;
import com.group.secondmind.model.ProjectStatus;
import com.group.secondmind.model.TaskStatus;
import com.group.secondmind.repository.AppointmentRepository;
import com.group.secondmind.repository.ProjectRepository;
import com.group.secondmind.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class DashboardService {

    private final TaskRepository taskRepository;
    private final AppointmentRepository appointmentRepository;
    private final ProjectRepository projectRepository;
    private final ProjectService projectService;

    public DashboardService(TaskRepository taskRepository,
                            AppointmentRepository appointmentRepository,
                            ProjectRepository projectRepository,
                            ProjectService projectService) {
        this.taskRepository = taskRepository;
        this.appointmentRepository = appointmentRepository;
        this.projectRepository = projectRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse snapshot(AppUser owner) {
        LocalDate today = LocalDate.now();
        var tasks = taskRepository.findByOwnerIdAndDueDateOrderByPriorityDescDueTimeAsc(owner.getId(), today)
                .stream().filter(task -> !task.isDone()).limit(5).map(TaskResponse::from).toList();
        var appointments = appointmentRepository.findByOwnerIdAndStartsAtBetweenOrderByStartsAtAsc(
                        owner.getId(), today.atStartOfDay(), today.plusDays(1).atStartOfDay().minusNanos(1))
                .stream().limit(4).map(AppointmentResponse::from).toList();
        var projects = projectRepository.findByOwnerIdAndStatusOrderByDeadlineAsc(owner.getId(), ProjectStatus.ACTIVE)
                .stream().limit(4).map(this::projectResponse).toList();

        return new DashboardResponse(
                new DashboardResponse.Summary(
                        taskRepository.countByOwnerIdAndStatusNot(owner.getId(), TaskStatus.DONE),
                        taskRepository.countByOwnerIdAndDueDateAndStatusNot(owner.getId(), today, TaskStatus.DONE),
                        appointments.size(),
                        projectRepository.countByOwnerIdAndStatus(owner.getId(), ProjectStatus.ACTIVE)
                ),
                tasks,
                appointments,
                projects
        );
    }

    private ProjectResponse projectResponse(Project project) {
        return ProjectResponse.from(
                project,
                projectService.progress(project),
                projectService.completedTasks(project),
                projectService.totalTasks(project)
        );
    }
}
