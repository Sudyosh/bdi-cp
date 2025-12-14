package th.or.bdi.fund.service.notificationschedule.adapter;

import java.util.List;

import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.entity.NotificationScheduleJpa;
import th.or.bdi.fund.repository.NotificationScheduleRepository;
import th.or.bdi.fund.service.notificationschedule.port.NotificationScheduleRepositoryPort;

@Repository
@RequiredArgsConstructor
public class NotificationScheduleAdapter implements NotificationScheduleRepositoryPort {
    private final NotificationScheduleRepository repository;

    @Override
    public NotificationScheduleJpa findByEntityTypeAndEntityIdAndNotifyType(String entityType, Integer entityId,
            String notifyType) {
        return repository.findByEntityTypeAndEntityIdAndNotifyType(entityType, entityId, notifyType)
                .orElse(null);
    }

    @Override
    public List<NotificationScheduleJpa> findAll() {
        return repository.findAll();
    }

    @Override
    public NotificationScheduleJpa save(NotificationScheduleJpa entity) {
        NotificationScheduleJpa saved = repository.save(entity);
        return saved;
    }

    @Override
    public List<NotificationScheduleJpa> findByEntityTypeAndEntityId(String entityType, Integer entityId) {
        return repository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    @Override
    public void deleteAll(List<NotificationScheduleJpa> entities) {
        repository.deleteAll(entities);
    }

}
