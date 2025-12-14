package th.or.bdi.fund.service.notificationschedule.mapper;

import java.time.LocalDateTime;

import th.or.bdi.fund.domain.valueobject.NotificationSchedule;
import th.or.bdi.fund.entity.NotificationScheduleJpa;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleRequest;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleResponse;
import th.or.bdi.fund.util.JsonUtils;

public class NotificationMapper {
    private NotificationMapper() {
    }

    public static NotificationScheduleJpa mapToJpa(Integer projectId, NotificationScheduleRequest req) {
        return NotificationScheduleJpa.builder()
                .entityType(NotificationSchedule.EntityType.PROJECT.name())
                .entityId(projectId)
                .notifyType(req.getNotifyType().name())
                .notifyDays(JsonUtils.toJson(req.getNotifyDays()))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public static NotificationScheduleJpa mapToJpa(Long id, Integer projectId, NotificationScheduleRequest req) {
        return NotificationScheduleJpa.builder()
                .id(id)
                .entityType(NotificationSchedule.EntityType.PROJECT.name())
                .entityId(projectId)
                .notifyType(req.getNotifyType().name())
                .notifyDays(JsonUtils.toJson(req.getNotifyDays()))
                .build();
    }

    public static NotificationScheduleResponse mapToResponse(NotificationScheduleJpa schedule) {
        return NotificationScheduleResponse.builder()
                .id(schedule.getId())
                .notifyType(schedule.getNotifyType())
                .notifyDays(JsonUtils.toList(schedule.getNotifyDays(), Integer.class))
                .notifiedDays(JsonUtils.toList(schedule.getNotifiedDays(), Integer.class))
                .targetDate(schedule.getTargetDate())
                .lastNotifiedAt(schedule.getLastNotifiedAt())
                .createdAt(schedule.getCreatedAt())
                .updatedAt(schedule.getUpdatedAt())
                .build();
    }
}
