package com.cliplet.service;

import com.cliplet.entity.Clipboard;
import com.cliplet.exception.ClipboardNotFoundException;
import com.cliplet.exception.ServerBusyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClipboardServiceTest {

    @Mock
    private ClipboardStorageService storageService;

    private ClipboardService clipboardService;

    @BeforeEach
    void setUp() {
        clipboardService = new ClipboardService(storageService);
    }

    @Test
    void createClipboard_WithValidRequest_ShouldSaveAndReturn() {
        // Arrange
        String content = "Hello Test";
        String expiration = "10m";
        Boolean burn = true;

        when(storageService.existsActiveByCode(any(String.class), any(LocalDateTime.class))).thenReturn(false);
        when(storageService.save(any(Clipboard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Clipboard clipboard = clipboardService.createClipboard(content, expiration, burn);

        // Assert
        assertNotNull(clipboard);
        assertEquals(content, clipboard.getContent());
        assertTrue(clipboard.getBurnAfterRead());
        assertEquals(6, clipboard.getCode().length());
        assertFalse(clipboard.getDeleted());
        assertEquals(0, clipboard.getViewCount());
        verify(storageService, times(1)).save(any(Clipboard.class));
    }

    @Test
    void createClipboard_WithInvalidContent_ShouldThrowException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> clipboardService.createClipboard("", "10m", true));
        assertThrows(IllegalArgumentException.class, () -> clipboardService.createClipboard(null, "10m", true));
    }

    @Test
    void createClipboard_WhenStorageBusy_ShouldThrowServerBusyException() {
        // Arrange
        String content = "Hello Test";
        // Mock storageService to always return true (meaning code is always taken)
        when(storageService.existsActiveByCode(any(String.class), any(LocalDateTime.class))).thenReturn(true);

        // Act & Assert
        assertThrows(ServerBusyException.class, () -> clipboardService.createClipboard(content, "10m", true));
    }

    @Test
    void retrieveClipboard_WithValidActiveCodeAndBurn_ShouldReturnAndSoftDelete() {
        // Arrange
        String code = "123456";
        Clipboard mockClipboard = new Clipboard(code, "Secured content", LocalDateTime.now(), LocalDateTime.now().plusMinutes(10), true);

        when(storageService.findActiveByCode(eq(code), any(LocalDateTime.class))).thenReturn(Optional.of(mockClipboard));
        when(storageService.save(any(Clipboard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Clipboard retrieved = clipboardService.retrieveClipboard(code);

        // Assert
        assertNotNull(retrieved);
        assertEquals("Secured content", retrieved.getContent());
        assertEquals(1, retrieved.getViewCount());
        assertTrue(retrieved.getDeleted()); // soft deleted because burnAfterRead is true
        verify(storageService, times(1)).save(retrieved);
    }

    @Test
    void retrieveClipboard_WithValidActiveCodeNoBurn_ShouldReturnAndIncrementViews() {
        // Arrange
        String code = "654321";
        Clipboard mockClipboard = new Clipboard(code, "Persistent content", LocalDateTime.now(), LocalDateTime.now().plusMinutes(10), false);

        when(storageService.findActiveByCode(eq(code), any(LocalDateTime.class))).thenReturn(Optional.of(mockClipboard));
        when(storageService.save(any(Clipboard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Clipboard retrieved = clipboardService.retrieveClipboard(code);

        // Assert
        assertNotNull(retrieved);
        assertEquals("Persistent content", retrieved.getContent());
        assertEquals(1, retrieved.getViewCount());
        assertFalse(retrieved.getDeleted()); // not soft deleted because burnAfterRead is false
        verify(storageService, times(1)).save(retrieved);
    }

    @Test
    void retrieveClipboard_WithInvalidCodeFormat_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> clipboardService.retrieveClipboard("123"));
        assertThrows(IllegalArgumentException.class, () -> clipboardService.retrieveClipboard("abcdef"));
    }

    @Test
    void retrieveClipboard_WhenNotFound_ShouldThrowClipboardNotFoundException() {
        // Arrange
        String code = "111111";
        when(storageService.findActiveByCode(eq(code), any(LocalDateTime.class))).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ClipboardNotFoundException.class, () -> clipboardService.retrieveClipboard(code));
    }
}
