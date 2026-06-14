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

import java.time.Instant;

@Entity
@Table(name = "focus_sessions")
public class FocusSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private TaskItem task;

    @Column(nullable = false)
    private int plannedMinutes;

    @Column(nullable = false)
    private Instant startedAt = Instant.now();

    @Column
    private Instant endedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FocusSessionStatus status = FocusSessionStatus.RUNNING;

    protected FocusSession() {
    }

    public FocusSession(AppUser owner, TaskItem task, int plannedMinutes) {
        this.owner = owner;
        this.task = task;
        this.plannedMinutes = plannedMinutes;
    }

    public Long getId() {
        return id;
    }

    public AppUser getOwner() {
        return owner;
    }

    public TaskItem getTask() {
        return task;
    }

    public int getPlannedMinutes() {
        return plannedMinutes;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public FocusSessionStatus getStatus() {
        return status;
    }

    public void complete() {
        requireRunning();
        status = FocusSessionStatus.COMPLETED;
        endedAt = Instant.now();
    }

    public void cancel() {
        requireRunning();
        status = FocusSessionStatus.CANCELED;
        endedAt = Instant.now();
    }

    private void requireRunning() {
        if (status != FocusSessionStatus.RUNNING) {
            throw new IllegalStateException("Esta sessão de foco já foi encerrada");
        }
    }
}
