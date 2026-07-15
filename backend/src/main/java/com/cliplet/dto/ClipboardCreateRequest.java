package com.cliplet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ClipboardCreateRequest {

    @NotBlank(message = "Content required")
    @Size(max = 100000, message = "Content cannot exceed 100000 characters")
    private String content;

    @Pattern(regexp = "^(10m|30m|1h|6h|24h)$", message = "Invalid expiration option. Must be 10m, 30m, 1h, 6h, or 24h.")
    private String expiration = "10m";

    private Boolean burnAfterRead = true;

    // Getters and Setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getExpiration() {
        return expiration;
    }

    public void setExpiration(String expiration) {
        this.expiration = expiration;
    }

    public Boolean getBurnAfterRead() {
        return burnAfterRead;
    }

    public void setBurnAfterRead(Boolean burnAfterRead) {
        this.burnAfterRead = burnAfterRead;
    }
}
