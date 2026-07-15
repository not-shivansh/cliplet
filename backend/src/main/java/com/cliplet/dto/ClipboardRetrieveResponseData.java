package com.cliplet.dto;

import java.time.LocalDateTime;

public class ClipboardRetrieveResponseData {

    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Integer views;
    private Boolean burnAfterRead;

    public ClipboardRetrieveResponseData() {
    }

    public ClipboardRetrieveResponseData(String content, LocalDateTime createdAt, LocalDateTime expiresAt, Integer views, Boolean burnAfterRead) {
        this.content = content;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.views = views;
        this.burnAfterRead = burnAfterRead;
    }

    // Getters and Setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Integer getViews() {
        return views;
    }

    public void setViews(Integer views) {
        this.views = views;
    }

    public Boolean getBurnAfterRead() {
        return burnAfterRead;
    }

    public void setBurnAfterRead(Boolean burnAfterRead) {
        this.burnAfterRead = burnAfterRead;
    }
}
