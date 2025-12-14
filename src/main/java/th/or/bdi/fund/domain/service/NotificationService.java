package th.or.bdi.fund.domain.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.entity.NotificationScheduleJpa;
import th.or.bdi.fund.util.JsonUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    public boolean shouldSendNotification(NotificationScheduleJpa schedule, LocalDate today) {
        if (schedule.getTargetDate() == null) {
            return false;
        }

        long daysRemaining = ChronoUnit.DAYS.between(today, schedule.getTargetDate());
        List<Integer> notifyDays = JsonUtils.toList(schedule.getNotifyDays(), Integer.class);
        List<Integer> notifiedDays = JsonUtils.toList(schedule.getNotifiedDays(), Integer.class);

        for (Integer notifyDay : notifyDays) {
            if (daysRemaining == notifyDay && !notifiedDays.contains(notifyDay)) {
                return true;
            }
        }
        return false;
    }

    public void markAsNotified(NotificationScheduleJpa schedule, int daysBefore) {
        List<Integer> notifiedDays = JsonUtils.toList(schedule.getNotifiedDays(), Integer.class);
        notifiedDays.add(daysBefore);
        schedule.setNotifiedDays(JsonUtils.toJson(notifiedDays));
        schedule.setLastNotifiedAt(LocalDateTime.now());
    }

    public void sendNotification(NotificationScheduleJpa schedule, int daysBefore) {
        log.info("🔔 แจ้งเตือน [{}] ล่วงหน้า {} วัน (target: {})",
                schedule.getNotifyType(), daysBefore, schedule.getTargetDate());
        // TODO: ส่งแจ้งเตือนไปที่ผู้ใช้งาน
    }
}
