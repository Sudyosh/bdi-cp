package th.or.bdi.fund.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.ApplicationStep;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fund_application_step_tracking")
public class ApplicationStepTrackingJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "grant_application_id", nullable = false)
    private GrantApplicationJpa grantApplication;

    @Enumerated(EnumType.STRING)
    private ApplicationStep step;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status;

    private LocalDateTime submittedAt; // เวลาที่ส่งข้อมูล step นี้

    private LocalDateTime reviewedAt; // เวลาที่ตรวจสอบ step นี้

    @Column(columnDefinition = "TEXT")
    private String reviewerComment; // ความคิดเห็นจากผู้ตรวจสอบ

    @ManyToOne
    @JoinColumn(name = "reviewed_by", nullable = true)
    private BDIUserJpa reviewedBy;

    private LocalDateTime revisionDueDate; // วันที่ต้องการแก้ไข

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
