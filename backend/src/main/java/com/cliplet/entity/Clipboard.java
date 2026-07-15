package com.cliplet.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "clipboards", indexes = {
    @Index(name = "idx_clipboard_code", columnList = "code"),
    @Index(name = "idx_clipboard_expires_at", columnList = "expires_at"),
    @Index(name = "idx_clipboard_created_at", columnList = "created_at")
})
public class Clipboard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @Column(name = "burn_after_read", nullable = false)
    private Boolean burnAfterRead = true;

    @Column(nullable = false)
    private Boolean deleted = false;

    public Clipboard() {
    }

    public Clipboard(String code, String content, LocalDateTime createdAt, LocalDateTime expiresAt, Boolean burnAfterRead) {
        this.code = code;
        this.content = content;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.burnAfterRead = burnAfterRead;
        this.viewCount = 0;
        this.deleted = false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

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

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Boolean getBurnAfterRead() {
        return burnAfterRead;
    }

    public void setBurnAfterRead(Boolean burnAfterRead) {
        this.burnAfterRead = burnAfterRead;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public void incrementViewCount() {
        this.viewCount++;
    }
}
