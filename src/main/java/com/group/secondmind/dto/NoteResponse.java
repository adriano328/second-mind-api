package com.group.secondmind.dto;

import com.group.secondmind.model.Note;

import java.time.LocalDateTime;

public record NoteResponse(Long id, String title, String content, LocalDateTime createdAt) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getContent(), note.getCreatedAt());
    }
}
