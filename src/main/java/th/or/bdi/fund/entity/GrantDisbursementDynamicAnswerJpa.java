package th.or.bdi.fund.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_grant_disbursement_dynamic_answers", uniqueConstraints = {
        @UniqueConstraint(name = "uk_disb_dynamic_plan_field", columnNames = { "disbursement_plan_id",
                "field_id" })
})
public class GrantDisbursementDynamicAnswerJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "file_id")
    private FileUploadJobJpa answerFile;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status;

    private LocalDateTime reviewedAt; // เวลาที่ตรวจสอบ step นี้

    @Column(columnDefinition = "TEXT")
    private String reviewerComment; // ความคิดเห็นจากผู้ตรวจสอบ

    @ManyToOne
    @JoinColumn(name = "reviewed_by", nullable = true)
    private BDIUserJpa reviewedBy;

    private LocalDateTime revisionDueDate; // วันที่ต้องการแก้ไข

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disbursement_plan_id", nullable = false)
    private GrantDisbursementPlanJpa disbursementPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "field_id", nullable = false)
    private ProjectDynamicFieldJpa field;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void changeToPendingReview() {
        this.status = DocumentStatus.PENDING_REVIEW;
    }
}
