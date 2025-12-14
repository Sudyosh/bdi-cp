package th.or.bdi.fund.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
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
@Table(name = "fund_grant_disbursement_plans")
@Entity
public class GrantDisbursementPlanJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grant_application_id", nullable = false, unique = true)
    private GrantApplicationJpa grantApplication;

    @Builder.Default
    @Column(name = "is_draft", nullable = false)
    private Boolean draft = Boolean.TRUE;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status;

    @Column(columnDefinition = "TEXT")
    private String reviewerComment; // ความคิดเห็นจากผู้ตรวจสอบ

    private LocalDateTime reviewedAt; // เวลาที่ตรวจสอบ step นี้

    @ManyToOne
    @JoinColumn(name = "reviewed_by", nullable = true)
    private BDIUserJpa reviewedBy;

    private LocalDateTime revisionDueDate; // วันที่ต้องการแก้ไข

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Builder.Default
    @OneToMany(mappedBy = "disbursementPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrantDisbursementInstallmentJpa> installments = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "disbursementPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrantDisbursementDynamicAnswerJpa> dynamicAnswers = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public static GrantDisbursementPlanJpa of(GrantApplicationJpa grantApplication) {
        return GrantDisbursementPlanJpa.builder()
                .grantApplication(grantApplication)
                .draft(Boolean.TRUE)
                .build();
    }

    public void addInstallment(GrantDisbursementInstallmentJpa installment) {
        if (installment == null) {
            return;
        }
        installment.setDisbursementPlan(this);
        this.installments.add(installment);
    }

    public void addDynamicAnswer(GrantDisbursementDynamicAnswerJpa answer) {
        if (answer == null) {
            return;
        }
        answer.setDisbursementPlan(this);
        this.dynamicAnswers.add(answer);
    }

    public void clearInstallments() {
        this.installments.clear();
    }

    public void clearDynamicAnswers() {
        this.dynamicAnswers.clear();
    }

    public void submitDisbursement(boolean isDraft) {
        if (isDraft) {
            this.status = DocumentStatus.DRAFT;
        } else {
            this.status = DocumentStatus.PENDING_REVIEW;
            this.submittedAt = LocalDateTime.now();
        }
    }

}
