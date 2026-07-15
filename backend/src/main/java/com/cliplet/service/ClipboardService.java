package com.cliplet.service;

import com.cliplet.entity.Clipboard;
import com.cliplet.exception.ClipboardNotFoundException;
import com.cliplet.exception.ServerBusyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class ClipboardService {

    private static final Logger logger = LoggerFactory.getLogger(ClipboardService.class);
    private static final int MAX_RETRIES = 100;
    private final SecureRandom random = new SecureRandom();

    private final ClipboardStorageService storageService;

    public ClipboardService(ClipboardStorageService storageService) {
        this.storageService = storageService;
    }

    public Clipboard createClipboard(String content, String expirationStr, Boolean burnAfterRead) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Content required");
        }
        if (content.length() > 100000) {
            throw new IllegalArgumentException("Content exceeds maximum limit of 100000 characters");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = calculateExpiration(now, expirationStr);

        String code = generateUniqueCode(now);
        boolean burn = burnAfterRead != null ? burnAfterRead : true;

        Clipboard clipboard = new Clipboard(code, content, now, expiresAt, burn);
        Clipboard saved = storageService.save(clipboard);
        logger.info("Created clipboard with code: {} expiring at: {}", code, expiresAt);
        return saved;
    }

    public Clipboard retrieveClipboard(String code) {
        if (code == null || !code.matches("\\d{6}")) {
            throw new IllegalArgumentException("Invalid code format. Must be exactly 6 digits.");
        }

        LocalDateTime now = LocalDateTime.now();
        Optional<Clipboard> optionalClipboard = storageService.findActiveByCode(code, now);

        if (optionalClipboard.isEmpty()) {
            logger.warn("Clipboard not found or expired for code: {}", code);
            throw new ClipboardNotFoundException("Clipboard not found");
        }

        Clipboard clipboard = optionalClipboard.get();
        clipboard.incrementViewCount();

        if (Boolean.TRUE.equals(clipboard.getBurnAfterRead())) {
            clipboard.setDeleted(true);
            logger.info("Clipboard with code: {} retrieved and marked as soft-deleted (burn-after-read).", code);
        } else {
            logger.info("Clipboard with code: {} retrieved. View count incremented.", code);
        }

        return storageService.save(clipboard);
    }

    private String generateUniqueCode(LocalDateTime now) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            // Generate number between 100000 and 999999
            int num = 100000 + random.nextInt(900000);
            String code = String.valueOf(num);

            if (!storageService.existsActiveByCode(code, now)) {
                return code;
            }
        }

        logger.error("Failed to generate a unique code after {} attempts", MAX_RETRIES);
        throw new ServerBusyException("Server busy");
    }

    private LocalDateTime calculateExpiration(LocalDateTime start, String durationStr) {
        if (durationStr == null) {
            return start.plusMinutes(10);
        }

        return switch (durationStr.trim().toLowerCase()) {
            case "10m" -> start.plusMinutes(10);
            case "30m" -> start.plusMinutes(30);
            case "1h" -> start.plusHours(1);
            case "6h" -> start.plusHours(6);
            case "24h" -> start.plusHours(24);
            default -> {
                logger.warn("Invalid expiration duration specified: '{}'. Defaulting to 10 minutes.", durationStr);
                yield start.plusMinutes(10);
            }
        };
    }
}
