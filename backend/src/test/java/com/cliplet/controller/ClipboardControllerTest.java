package com.cliplet.controller;

import com.cliplet.config.SecurityConfig;
import com.cliplet.dto.ClipboardCreateRequest;
import com.cliplet.dto.ClipboardRetrieveRequest;
import com.cliplet.entity.Clipboard;
import com.cliplet.exception.ClipboardNotFoundException;
import com.cliplet.service.ClipboardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ClipboardController.class)
@Import(SecurityConfig.class)
class ClipboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClipboardService clipboardService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createClipboard_WithValidRequest_ShouldReturn201() throws Exception {
        // Arrange
        ClipboardCreateRequest request = new ClipboardCreateRequest();
        request.setContent("Test string content");
        request.setExpiration("30m");
        request.setBurnAfterRead(true);

        Clipboard mockClipboard = new Clipboard("123456", "Test string content", LocalDateTime.now(), LocalDateTime.now().plusMinutes(30), true);

        when(clipboardService.createClipboard(eq("Test string content"), eq("30m"), eq(true)))
                .thenReturn(mockClipboard);

        // Act & Assert
        mockMvc.perform(post("/api/v1/clipboards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Clipboard created"))
                .andExpect(jsonPath("$.data.code").value("123456"))
                .andExpect(jsonPath("$.data.expiresAt").exists());
    }

    @Test
    void createClipboard_WithBlankContent_ShouldReturn400() throws Exception {
        // Arrange
        ClipboardCreateRequest request = new ClipboardCreateRequest();
        request.setContent("   "); // blank content

        // Act & Assert
        mockMvc.perform(post("/api/v1/clipboards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation errors: [content: Content required]"));
    }

    @Test
    void retrieveClipboard_WithValidCode_ShouldReturn200() throws Exception {
        // Arrange
        ClipboardRetrieveRequest request = new ClipboardRetrieveRequest();
        request.setCode("654321");

        Clipboard mockClipboard = new Clipboard("654321", "Mocked content", LocalDateTime.now(), LocalDateTime.now().plusMinutes(10), false);
        mockClipboard.incrementViewCount();

        when(clipboardService.retrieveClipboard(eq("654321"))).thenReturn(mockClipboard);

        // Act & Assert
        mockMvc.perform(post("/api/v1/clipboards/retrieve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").value("Mocked content"))
                .andExpect(jsonPath("$.data.views").value(1))
                .andExpect(jsonPath("$.data.burnAfterRead").value(false));
    }

    @Test
    void retrieveClipboard_WhenNotFound_ShouldReturn404() throws Exception {
        // Arrange
        ClipboardRetrieveRequest request = new ClipboardRetrieveRequest();
        request.setCode("000000");

        when(clipboardService.retrieveClipboard(eq("000000")))
                .thenThrow(new ClipboardNotFoundException("Clipboard not found"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/clipboards/retrieve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Clipboard not found"));
    }

    @Test
    void healthCheck_ShouldReturnOK() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }
}
