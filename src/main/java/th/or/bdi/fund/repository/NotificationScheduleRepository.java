package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.NotificationScheduleJpa;

public interface NotificationScheduleRepository extends JpaRepository<NotificationScheduleJpa, Long> {
    Optional<NotificationScheduleJpa> findByEntityTypeAndEntityIdAndNotifyType(String entityType, Integer entityId,
            String notifyType);

    List<NotificationScheduleJpa> findByEntityTypeAndEntityId(String entityType, Integer entityId);
}
