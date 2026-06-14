package com.group.secondmind.service;

import com.group.secondmind.dto.NoteForm;
import com.group.secondmind.dto.NoteResponse;
import com.group.secondmind.dto.QuickCaptureForm;
import com.group.secondmind.dto.TaskForm;
import com.group.secondmind.dto.TaskResponse;
import com.group.secondmind.model.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuickCaptureService {

    private final TaskService taskService;
    private final NoteService noteService;

    public QuickCaptureService(TaskService taskService, NoteService noteService) {
        this.taskService = taskService;
        this.noteService = noteService;
    }

    @Transactional
    public CaptureResult capture(AppUser owner, QuickCaptureForm form) {
        if ("note".equalsIgnoreCase(form.getType())) {
            NoteForm note = new NoteForm();
            note.setTitle(form.getTitle());
            note.setContent(form.getContent() == null || form.getContent().isBlank()
                    ? form.getTitle()
                    : form.getContent());
            return new CaptureResult("note", NoteResponse.from(noteService.create(owner, note)));
        }

        TaskForm task = new TaskForm();
        task.setTitle(form.getTitle());
        task.setDescription(form.getContent());
        task.setCategory(form.getCategory());
        task.setPriority(form.getPriority());
        task.setDueDate(form.getDate());
        task.setDueTime(form.getTime());
        return new CaptureResult("task", TaskResponse.from(taskService.create(owner, task)));
    }

    public record CaptureResult(String type, Object item) {
    }
}
