package th.or.bdi.fund.service.notificationschedule.port;

import java.util.List;

import th.or.bdi.fund.entity.NotificationScheduleJpa;

public interface NotificationScheduleRepositoryPort {

    NotificationScheduleJpa findByEntityTypeAndEntityIdAndNotifyType(String entityType, Integer entityId,
            String notifyType);

    List<NotificationScheduleJpa> findAll();

    NotificationScheduleJpa save(NotificationScheduleJpa entity);

    List<NotificationScheduleJpa> findByEntityTypeAndEntityId(String entityType, Integer entityId);

    void deleteAll(List<NotificationScheduleJpa> entities);
}
