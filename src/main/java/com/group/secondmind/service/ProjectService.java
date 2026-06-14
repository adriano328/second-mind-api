package com.group.secondmind.service;

import com.group.secondmind.dto.ProjectForm;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.Project;
import com.group.secondmind.model.ProjectStatus;
import com.group.secondmind.model.TaskStatus;
import com.group.secondmind.repository.ProjectRepository;
import com.group.secondmind.repository.TaskRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public Project create(AppUser owner, ProjectForm form) {
        return projectRepository.save(new Project(
                owner,
                form.getName().trim(),
                form.getDescription(),
                form.getColor(),
                form.getDeadline()
        ));
    }

    @Transactional
    public Project update(AppUser owner, Long projectId, ProjectForm form) {
        Project project = ownedProject(owner, projectId);
        project.update(form.getName().trim(), form.getDescription(), form.getColor(), form.getDeadline());
        return project;
    }

    @Transactional(readOnly = true)
    public List<Project> list(AppUser owner, ProjectStatus status) {
        return projectRepository.findByOwnerIdAndStatusOrderByDeadlineAsc(owner.getId(), status);
    }

    @Transactional(readOnly = true)
    public int progress(Project project) {
        long total = taskRepository.countByProjectId(project.getId());
        if (total == 0) {
            return 0;
        }
        return (int) Math.round(taskRepository.countByProjectIdAndStatus(project.getId(), TaskStatus.DONE) * 100.0 / total);
    }

    @Transactional(readOnly = true)
    public long totalTasks(Project project) {
        return taskRepository.countByProjectId(project.getId());
    }

    @Transactional(readOnly = true)
    public long completedTasks(Project project) {
        return taskRepository.countByProjectIdAndStatus(project.getId(), TaskStatus.DONE);
    }

    @Transactional
    public void changeStatus(AppUser owner, Long projectId, ProjectStatus status) {
        Project project = ownedProject(owner, projectId);
        project.setStatus(status);
    }

    @Transactional
    public void delete(AppUser owner, Long projectId) {
        Project project = ownedProject(owner, projectId);
        if (taskRepository.countByProjectId(projectId) > 0) {
            project.setStatus(ProjectStatus.ARCHIVED);
            return;
        }
        projectRepository.delete(project);
    }

    private Project ownedProject(AppUser owner, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado"));
        if (!project.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Projeto não pertence ao usuário");
        }
        return project;
    }
}
