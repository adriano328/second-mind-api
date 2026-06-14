package com.group.secondmind.service;

import com.group.secondmind.dto.FocusSessionRequest;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.FocusSession;
import com.group.secondmind.model.FocusSessionStatus;
import com.group.secondmind.model.TaskItem;
import com.group.secondmind.repository.FocusSessionRepository;
import com.group.secondmind.repository.TaskRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class FocusSessionService {

    private final FocusSessionRepository focusSessionRepository;
    private final TaskRepository taskRepository;

    public FocusSessionService(FocusSessionRepository focusSessionRepository, TaskRepository taskRepository) {
        this.focusSessionRepository = focusSessionRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public FocusSession start(AppUser owner, FocusSessionRequest request) {
        if (focusSessionRepository.existsByOwnerIdAndStatus(owner.getId(), FocusSessionStatus.RUNNING)) {
            throw new IllegalStateException("Já existe uma sessão de foco em andamento");
        }
        TaskItem task = taskRepository.findWithProjectById(request.taskId())
                .orElseThrow(() -> new IllegalArgumentException("Tarefa não encontrada"));
        if (!task.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Tarefa não pertence ao usuário");
        }
        int plannedMinutes = request.plannedMinutes() == null ? 25 : request.plannedMinutes();
        return focusSessionRepository.save(new FocusSession(owner, task, plannedMinutes));
    }

    @Transactional(readOnly = true)
    public List<FocusSession> today(AppUser owner) {
        ZoneId zone = ZoneId.systemDefault();
        return focusSessionRepository.findByOwnerIdAndStartedAtBetweenOrderByStartedAtDesc(
                owner.getId(),
                LocalDate.now().atStartOfDay(zone).toInstant(),
                LocalDate.now().plusDays(1).atStartOfDay(zone).toInstant()
        );
    }

    @Transactional
    public FocusSession complete(AppUser owner, Long sessionId) {
        FocusSession session = ownedSession(owner, sessionId);
        session.complete();
        return session;
    }

    @Transactional
    public FocusSession cancel(AppUser owner, Long sessionId) {
        FocusSession session = ownedSession(owner, sessionId);
        session.cancel();
        return session;
    }

    private FocusSession ownedSession(AppUser owner, Long sessionId) {
        FocusSession session = focusSessionRepository.findWithTaskById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Sessão de foco não encontrada"));
        if (!session.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Sessão de foco não pertence ao usuário");
        }
        return session;
    }
}
