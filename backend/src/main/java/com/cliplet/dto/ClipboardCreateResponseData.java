package com.cliplet.dto;

import java.time.LocalDateTime;

public class ClipboardCreateResponseData {

    private String code;
    private LocalDateTime expiresAt;

    public ClipboardCreateResponseData() {
    }

    public ClipboardCreateResponseData(String code, LocalDateTime expiresAt) {
        this.code = code;
        this.expiresAt = expiresAt;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
