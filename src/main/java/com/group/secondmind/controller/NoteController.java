package com.group.secondmind.controller;

import com.group.secondmind.dto.NoteForm;
import com.group.secondmind.dto.NoteResponse;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.service.CurrentUserService;
import com.group.secondmind.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {

    private final NoteService noteService;
    private final CurrentUserService currentUserService;

    public NoteController(NoteService noteService, CurrentUserService currentUserService) {
        this.noteService = noteService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<NoteResponse> list(Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return noteService.list(owner).stream().map(NoteResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse create(@Valid @RequestBody NoteForm form, Authentication authentication) {
        return NoteResponse.from(noteService.create(currentUserService.require(authentication), form));
    }

    @PutMapping("/{noteId}")
    public NoteResponse update(
            @PathVariable Long noteId,
            @Valid @RequestBody NoteForm form,
            Authentication authentication) {
        return NoteResponse.from(noteService.update(currentUserService.require(authentication), noteId, form));
    }

    @DeleteMapping("/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long noteId, Authentication authentication) {
        noteService.delete(currentUserService.require(authentication), noteId);
    }
}
