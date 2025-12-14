package th.or.bdi.fund.scheduler;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.service.file.FileCleanupService;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileCleanupScheduler {

    private final FileCleanupService fileCleanupService;

    @Value("${app.file.cleanup.enabled:true}")
    private boolean cleanupEnabled;

    @Value("${app.file.cleanup.cron:0 0 2 * * ?}") // ทุกวันเวลา 2:00 น.
    private String cleanupCron;

    /**
     * Scheduler สำหรับลบไฟล์ที่ไม่ได้ใช้และหมดอายุแล้ว
     * ทำงานทุกวันเวลา 2:00 น. ตามค่า default
     */
    @Scheduled(cron = "${app.file.cleanup.cron:0 0 2 * * ?}")
    public void scheduledFileCleanup() {
        if (!cleanupEnabled) {
            log.info("File cleanup scheduler is disabled");
            return;
        }

        log.info("Starting scheduled file cleanup at cron: {}", cleanupCron);

        try {
            fileCleanupService.cleanupUnusedExpiredFiles();
            log.info("Scheduled file cleanup completed successfully");
        } catch (Exception e) {
            log.error("Error during scheduled file cleanup", e);
            // ไม่ throw exception เพื่อไม่ให้ scheduler หยุดทำงาน
        }
    }

}
