package com.cliplet.exception;

public class ClipboardNotFoundException extends RuntimeException {
    public ClipboardNotFoundException(String message) {
        super(message);
    }
}
