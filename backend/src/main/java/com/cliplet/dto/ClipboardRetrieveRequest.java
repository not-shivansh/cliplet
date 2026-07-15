package com.cliplet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ClipboardRetrieveRequest {

    @NotBlank(message = "Code required")
    @Pattern(regexp = "^\\d{6}$", message = "Invalid code. Must be exactly 6 digits with no letters or spaces.")
    private String code;

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
