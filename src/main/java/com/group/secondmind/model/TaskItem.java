package com.group.secondmind.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "tasks")
public class TaskItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 800)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.TODO;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalTime dueTime;

    @Column(nullable = false)
    private boolean focusEnabled;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected TaskItem() {
    }

    public TaskItem(AppUser owner, String title, String description, Category category, Priority priority,
                    LocalDate dueDate, LocalTime dueTime, Project project, boolean focusEnabled) {
        this.owner = owner;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.project = project;
        this.focusEnabled = focusEnabled;
    }

    public Long getId() {
        return id;
    }

    public AppUser getOwner() {
        return owner;
    }

    public Project getProject() {
        return project;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public Priority getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalTime getDueTime() {
        return dueTime;
    }

    public boolean isFocusEnabled() {
        return focusEnabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public boolean isOverdue() {
        return !isDone() && dueDate.isBefore(LocalDate.now());
    }

    public void toggleDone() {
        status = status == TaskStatus.DONE ? TaskStatus.TODO : TaskStatus.DONE;
    }

    public void update(String title, String description, Category category, Priority priority,
                       LocalDate dueDate, LocalTime dueTime, Project project, boolean focusEnabled) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.project = project;
        this.focusEnabled = focusEnabled;
    }

    public void changeStatus(TaskStatus status) {
        this.status = status;
    }
}
