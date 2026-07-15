package com.cliplet.scheduler;

import com.cliplet.entity.Clipboard;
import com.cliplet.service.ClipboardStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ClipboardCleanupScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ClipboardCleanupScheduler.class);

    private final ClipboardStorageService storageService;

    public ClipboardCleanupScheduler(ClipboardStorageService storageService) {
        this.storageService = storageService;
    }

    // Run every minute (at second 0 of every minute)
    @Scheduled(cron = "0 * * * * *")
    public void cleanupClipboards() {
        logger.info("Scheduler execution: Starting clipboard cleanup process.");
        LocalDateTime now = LocalDateTime.now();

        try {
            // 1. Clean up expired clipboards (where expiresAt <= now and deleted = false)
            List<Clipboard> expired = storageService.findExpired(now);
            if (!expired.isEmpty()) {
                storageService.deleteAll(expired);
                logger.info("Scheduler execution: Cleaned up {} expired clipboards.", expired.size());
            }

            // 2. Clean up soft-deleted/burned clipboards (where deleted = true)
            List<Clipboard> softDeleted = storageService.findSoftDeleted();
            if (!softDeleted.isEmpty()) {
                storageService.deleteAll(softDeleted);
                logger.info("Scheduler execution: Cleaned up {} burned/soft-deleted clipboards.", softDeleted.size());
            }
            
            logger.info("Scheduler execution: Clipboard cleanup process completed successfully.");
        } catch (Exception e) {
            logger.error("Scheduler execution error: Failed to complete cleanup: ", e);
        }
    }
}
