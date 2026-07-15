package com.cliplet.controller;

import com.cliplet.dto.*;
import com.cliplet.entity.Clipboard;
import com.cliplet.service.ClipboardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ClipboardController {

    private final ClipboardService clipboardService;

    public ClipboardController(ClipboardService clipboardService) {
        this.clipboardService = clipboardService;
    }

    @PostMapping("/clipboards")
    public ResponseEntity<ApiResponse<ClipboardCreateResponseData>> createClipboard(
            @Valid @RequestBody ClipboardCreateRequest request) {
        
        Clipboard clipboard = clipboardService.createClipboard(
                request.getContent(),
                request.getExpiration(),
                request.getBurnAfterRead()
        );

        ClipboardCreateResponseData data = new ClipboardCreateResponseData(
                clipboard.getCode(),
                clipboard.getExpiresAt()
        );

        ApiResponse<ClipboardCreateResponseData> response = new ApiResponse<>(
                true,
                "Clipboard created",
                data
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/clipboards/retrieve")
    public ResponseEntity<ApiResponse<ClipboardRetrieveResponseData>> retrieveClipboard(
            @Valid @RequestBody ClipboardRetrieveRequest request) {

        Clipboard clipboard = clipboardService.retrieveClipboard(request.getCode());

        ClipboardRetrieveResponseData data = new ClipboardRetrieveResponseData(
                clipboard.getContent(),
                clipboard.getCreatedAt(),
                clipboard.getExpiresAt(),
                clipboard.getViewCount(),
                clipboard.getBurnAfterRead()
        );

        ApiResponse<ClipboardRetrieveResponseData> response = new ApiResponse<>(
                true,
                data
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> getHealth() {
        return ResponseEntity.ok("OK");
    }
}
