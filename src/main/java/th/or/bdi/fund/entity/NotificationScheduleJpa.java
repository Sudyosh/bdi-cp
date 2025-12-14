package th.or.bdi.fund.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fund_notification_schedule")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationScheduleJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType; // เช่น PROJECT / CONTRACT

    @Column(name = "entity_id", nullable = false)
    private Integer entityId;

    @Column(name = "notify_type", nullable = false, length = 100)
    private String notifyType; // เช่น PAYMENT_DUE, CONTRACT_END

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    // ใช้ @Convert หรือ @JdbcTypeCode(JsonType)
    @Column(name = "notify_days", columnDefinition = "json")
    private String notifyDays; // JSON เช่น [30,15,7]

    @Column(name = "notified_days", columnDefinition = "json")
    private String notifiedDays; // JSON เช่น [15]

    @Column(name = "last_notified_at")
    private LocalDateTime lastNotifiedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    

}