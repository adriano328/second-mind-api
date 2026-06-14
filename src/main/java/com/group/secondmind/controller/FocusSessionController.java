package com.group.secondmind.controller;

import com.group.secondmind.dto.FocusSessionRequest;
import com.group.secondmind.dto.FocusSessionResponse;
import com.group.secondmind.model.AppUser;
import com.group.secondmind.service.CurrentUserService;
import com.group.secondmind.service.FocusSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/focus-sessions")
public class FocusSessionController {

    private final FocusSessionService focusSessionService;
    private final CurrentUserService currentUserService;

    public FocusSessionController(
            FocusSessionService focusSessionService,
            CurrentUserService currentUserService) {
        this.focusSessionService = focusSessionService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<FocusSessionResponse> today(Authentication authentication) {
        AppUser owner = currentUserService.require(authentication);
        return focusSessionService.today(owner).stream().map(FocusSessionResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FocusSessionResponse start(
            @Valid @RequestBody FocusSessionRequest request,
            Authentication authentication) {
        return FocusSessionResponse.from(
                focusSessionService.start(currentUserService.require(authentication), request));
    }

    @PostMapping("/{sessionId}/complete")
    public FocusSessionResponse complete(@PathVariable Long sessionId, Authentication authentication) {
        return FocusSessionResponse.from(
                focusSessionService.complete(currentUserService.require(authentication), sessionId));
    }

    @PostMapping("/{sessionId}/cancel")
    public FocusSessionResponse cancel(@PathVariable Long sessionId, Authentication authentication) {
        return FocusSessionResponse.from(
                focusSessionService.cancel(currentUserService.require(authentication), sessionId));
    }
}
