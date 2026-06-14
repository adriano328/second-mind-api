package com.group.secondmind.service;

import com.group.secondmind.dto.NoteForm;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.model.Note;
import com.group.secondmind.repository.NoteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<Note> list(AppUser owner) {
        return noteRepository.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
    }

    @Transactional
    public Note create(AppUser owner, NoteForm form) {
        return noteRepository.save(new Note(owner, form.getTitle().trim(), form.getContent().trim()));
    }

    @Transactional
    public Note update(AppUser owner, Long noteId, NoteForm form) {
        Note note = ownedNote(owner, noteId);
        note.update(form.getTitle().trim(), form.getContent().trim());
        return note;
    }

    @Transactional
    public void delete(AppUser owner, Long noteId) {
        noteRepository.delete(ownedNote(owner, noteId));
    }

    private Note ownedNote(AppUser owner, Long noteId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Nota não encontrada"));
        if (!note.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Nota não pertence ao usuário");
        }
        return note;
    }
}
