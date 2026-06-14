package com.group.secondmind.controller;

import com.group.secondmind.dto.QuickCaptureForm;
import com.group.secondmind.service.CurrentUserService;
import com.group.secondmind.service.QuickCaptureService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/capture")
public class QuickCaptureController {

    private final QuickCaptureService quickCaptureService;
    private final CurrentUserService currentUserService;

    public QuickCaptureController(QuickCaptureService quickCaptureService, CurrentUserService currentUserService) {
        this.quickCaptureService = quickCaptureService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuickCaptureService.CaptureResult capture(
            @Valid @RequestBody QuickCaptureForm form,
            Authentication authentication) {
        return quickCaptureService.capture(currentUserService.require(authentication), form);
    }
}
