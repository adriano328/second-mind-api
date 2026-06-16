package com.group.secondmind.service;

import com.group.secondmind.dto.TaskForm;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.Project;
import com.group.secondmind.model.TaskItem;
import com.group.secondmind.model.TaskStatus;
import com.group.secondmind.repository.ProjectRepository;
import com.group.secondmind.repository.TaskRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public TaskItem create(AppUser owner, TaskForm form) {
        Project project = findOwnedProject(owner, form.getProjectId());

        return taskRepository.save(new TaskItem(
                owner,
                form.getTitle().trim(),
                form.getDescription(),
                form.getCategory(),
                form.getPriority(),
                form.getDueDate(),
                form.getDueTime(),
                project,
                form.isFocusEnabled()
        ));
    }

    @Transactional
    public TaskItem update(AppUser owner, Long taskId, TaskForm form) {
        TaskItem task = ownedTask(owner, taskId);
        task.update(
                form.getTitle().trim(),
                form.getDescription(),
                form.getCategory(),
                form.getPriority(),
                form.getDueDate(),
                form.getDueTime(),
                findOwnedProject(owner, form.getProjectId()),
                form.isFocusEnabled()
        );
        return task;
    }

    @Transactional(readOnly = true)
    public List<TaskItem> findForFilter(AppUser owner, String filter) {
        return findForFilter(owner, filter, null);
    }

    @Transactional(readOnly = true)
    public List<TaskItem> findForFilter(AppUser owner, String filter, Long projectId) {
        if (projectId != null) {
            findOwnedProject(owner, projectId);
            return findForProjectFilter(owner, filter, projectId);
        }

        LocalDate today = LocalDate.now();
        return switch (filter.toLowerCase()) {
            case "tomorrow" -> taskRepository.findByOwnerIdAndDueDateOrderByPriorityDescDueTimeAsc(owner.getId(), today.plusDays(1));
            case "week" -> taskRepository.findByOwnerIdAndDueDateBetweenOrderByDueDateAscDueTimeAsc(owner.getId(), today, today.plusDays(7));
            case "overdue" -> taskRepository.findByOwnerIdAndDueDateBeforeAndStatusNotOrderByDueDateAsc(owner.getId(), today, TaskStatus.DONE);
            case "all" -> taskRepository.findByOwnerIdOrderByDueDateAscDueTimeAsc(owner.getId());
            default -> taskRepository.findByOwnerIdAndDueDateOrderByPriorityDescDueTimeAsc(owner.getId(), today);
        };
    }

    private List<TaskItem> findForProjectFilter(AppUser owner, String filter, Long projectId) {
        LocalDate today = LocalDate.now();
        return switch (filter.toLowerCase()) {
            case "today" -> taskRepository.findByOwnerIdAndProjectIdAndDueDateOrderByPriorityDescDueTimeAsc(
                    owner.getId(), projectId, today);
            case "tomorrow" -> taskRepository.findByOwnerIdAndProjectIdAndDueDateOrderByPriorityDescDueTimeAsc(
                    owner.getId(), projectId, today.plusDays(1));
            case "week" -> taskRepository.findByOwnerIdAndProjectIdAndDueDateBetweenOrderByDueDateAscDueTimeAsc(
                    owner.getId(), projectId, today, today.plusDays(7));
            case "overdue" -> taskRepository.findByOwnerIdAndProjectIdAndDueDateBeforeAndStatusNotOrderByDueDateAsc(
                    owner.getId(), projectId, today, TaskStatus.DONE);
            case "all" -> taskRepository.findByOwnerIdAndProjectIdOrderByDueDateAscDueTimeAsc(owner.getId(), projectId);
            default -> taskRepository.findByOwnerIdAndProjectIdAndDueDateOrderByPriorityDescDueTimeAsc(
                    owner.getId(), projectId, today);
        };
    }

    @Transactional
    public void toggle(AppUser owner, Long taskId) {
        TaskItem task = ownedTask(owner, taskId);
        task.toggleDone();
    }

    @Transactional
    public TaskItem changeStatus(AppUser owner, Long taskId, TaskStatus status) {
        TaskItem task = ownedTask(owner, taskId);
        task.changeStatus(status);
        return task;
    }

    @Transactional
    public void delete(AppUser owner, Long taskId) {
        TaskItem task = ownedTask(owner, taskId);
        taskRepository.delete(task);
    }

    private TaskItem ownedTask(AppUser owner, Long taskId) {
        TaskItem task = taskRepository.findWithProjectById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada"));
        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Tarefa não pertence ao usuário");
        }
        return task;
    }

    private Project findOwnedProject(AppUser owner, Long projectId) {
        if (projectId == null) {
            return null;
        }
        return projectRepository.findById(projectId)
                .filter(item -> item.getOwner().getId().equals(owner.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Projeto inválido"));
    }
}
