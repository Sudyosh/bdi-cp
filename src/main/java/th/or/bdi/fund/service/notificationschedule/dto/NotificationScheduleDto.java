package th.or.bdi.fund.service.notificationschedule.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.NotificationSchedule;

public class NotificationScheduleDto {

    @Value
    @Builder
    public static class NotificationScheduleRequest {
        Long id;

        @NotNull(message = "error.project_notification_schedule.notify_type.required")
        NotificationSchedule.NotifyType notifyType;

        @NotNull(message = "error.project_notification_schedule.notify_days.required")
        List<Integer> notifyDays;
    }

    @Value
    @Builder
    public static class NotificationScheduleResponse {
        private Long id;
        private String notifyType;
        private List<Integer> notifyDays;
        private List<Integer> notifiedDays;
        private LocalDate targetDate;
        private LocalDateTime lastNotifiedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
