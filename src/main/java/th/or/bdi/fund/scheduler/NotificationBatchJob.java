package th.or.bdi.fund.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.service.notificationschedule.NotificationScheduleService;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationBatchJob {

    private final NotificationScheduleService notificationScheduleService;

    @Scheduled(cron = "0 0 0 * * *")
    public void processNotifications() {
        log.info("Starting notification batch job...");
        notificationScheduleService.processNotifications();
        log.info("Notification batch job completed.");
    }
}