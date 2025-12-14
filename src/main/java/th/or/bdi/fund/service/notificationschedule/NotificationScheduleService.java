package th.or.bdi.fund.service.notificationschedule;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.service.NotificationService;
import th.or.bdi.fund.domain.valueobject.NotificationSchedule;
import th.or.bdi.fund.entity.NotificationScheduleJpa;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.NotificationScheduleRepository;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleRequest;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleResponse;
import th.or.bdi.fund.service.notificationschedule.mapper.NotificationMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationScheduleService {

    private final NotificationScheduleRepository notificationScheduleRepo;
    private final NotificationService notificationService;

    public NotificationScheduleResponse getNotificationSchedule(NotificationSchedule.EntityType entityType,
            Integer entityId,
            NotificationSchedule.NotifyType notifyType) {
        NotificationScheduleJpa schedule = notificationScheduleRepo.findByEntityTypeAndEntityIdAndNotifyType(
                entityType.name(),
                entityId,
                notifyType.name()).orElseThrow(
                        () -> new BaseNotFoundException("error.notification_schedule.notfound", entityType, entityId,
                                notifyType));

        return NotificationMapper.mapToResponse(schedule);
    }

    public void createNotificationSchedule(Integer projectId, NotificationScheduleRequest req) {
        if (req == null) {
            return;
        }

        NotificationScheduleJpa schedule = NotificationMapper.mapToJpa(projectId, req);
        notificationScheduleRepo.save(schedule);
    }

    public void updateNotificationSchedule(Integer projectId, NotificationScheduleRequest req) {
        if (req == null) {
            return;
        }

        NotificationScheduleJpa schedule = NotificationMapper.mapToJpa(req.getId(), projectId, req);
        notificationScheduleRepo.save(schedule);
    }

    public void processNotifications() {
        LocalDate today = LocalDate.now();
        List<NotificationScheduleJpa> schedules = notificationScheduleRepo.findAll();

        for (NotificationScheduleJpa schedule : schedules) {
            if (notificationService.shouldSendNotification(schedule, today)) {
                int daysBefore = calculateDaysBefore(schedule, today);
                notificationService.sendNotification(schedule, daysBefore);
                notificationService.markAsNotified(schedule, daysBefore);
                notificationScheduleRepo.save(schedule);
            }
        }
    }

    private int calculateDaysBefore(NotificationScheduleJpa schedule, LocalDate today) {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(today, schedule.getTargetDate());
    }

    public void deleteByProjectId(Integer projectId) {
        List<NotificationScheduleJpa> schedules = notificationScheduleRepo.findByEntityTypeAndEntityId(
                NotificationSchedule.EntityType.PROJECT.name(), projectId);
        notificationScheduleRepo.deleteAll(schedules);
        log.info("Deleted notification schedules for project {}", projectId);
    }
}
