package th.or.bdi.fund.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus.SubmitDocumentStatus;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.TechSector;

@Slf4j
@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fund_grant_applications")
public class GrantApplicationJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_code", length = 20, unique = true)
    private String applicationCode;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private BDIUserJpa user;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = true)
    private BDIAccCompanyJpa company;

    private String registrationMode;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus.Status applicationStatus;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus.SubmitDocumentStatus submitDocumentStatus;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus.DisbursementStatus disbursementStatus;

    /**
     * Overall Status ที่รวมสถานะจากทั้ง 3 phase
     * ใช้สำหรับ dashboard และการนับจำนวนที่ง่ายขึ้น
     * อัพเดทอัตโนมัติเมื่อ status ใดๆ เปลี่ยน
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "current_status")
    private ApplicationStatus.OverallStatus currentStatus;

    @Builder.Default
    @ManyToMany
    @JoinTable(name = "fund_grant_application_map_business_types", joinColumns = @JoinColumn(name = "grant_application_id"), inverseJoinColumns = @JoinColumn(name = "business_type_id"))
    private Set<BDIAccBusinessTypeJpa> businessTypes = new HashSet<>(); // ประเภทธุรกิจ

    @Builder.Default
    @ManyToMany
    @JoinTable(name = "fund_grant_application_map_industry_types", joinColumns = @JoinColumn(name = "grant_application_id"), inverseJoinColumns = @JoinColumn(name = "industry_type_id"))
    private Set<BDIAccIndustryTypeJpa> subBusinessTypes = new HashSet<>(); // ประเภทอุตสาหกรรม

    @Builder.Default
    @OneToMany(mappedBy = "grantApplication", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ApplicationStepTrackingJpa> applicationStepTrackings = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "grantApplication", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GrantApplicationScoreJpa> grantApplicationScores = new HashSet<>();

    @Enumerated(EnumType.STRING)
    private TechSector techSector;

    private String projectDescription; // คำอธิบายโครงการ

    @OneToOne
    @JoinColumn(name = "project_present_document_file_id", nullable = true)
    private FileUploadJobJpa projectPresentDocument; // เอกสารนำเสนอโครงการ

    private LocalDateTime submittedAt; // เวลาที่ส่งคำขอ

    @Column(name = "suggestion", length = 2000, nullable = true)
    private String suggestion;

    @Column(name = "e_sarabun", length = 20, nullable = true)
    private String eSarabun;

    @Column(name = "e_sarabun_date")
    private LocalDateTime eSarabunDate;

    private Boolean confirmApproveDocument;

    @OneToOne
    @JoinColumn(name = "approval_document_file_id", nullable = true)
    private FileUploadJobJpa approvalDocument;

    @Builder.Default
    @OneToMany(mappedBy = "grantApplication", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ApplicationDocumentJpa> applicationDocuments = new HashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "grantApplication", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ApplicationFormAnswersJpa> applicationFormAnswers = new HashSet<>();

    @Builder.Default
    private boolean isDeleted = false;

    @Builder.Default
    private LocalDateTime deletedAt = null;

    @Builder.Default
    private Long deletedBy = null;

    private LocalDateTime registeredAt;
    private LocalDateTime updatedAt;

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void updateApplicationStatus() {
        ApplicationStatus.Status newStatus = null;

        if (this.applicationStepTrackings.parallelStream()
                .anyMatch(
                        stepTracking -> stepTracking.getStatus() == DocumentStatus.INCONSISTENT_ATTRIBUTES)) {
            newStatus = ApplicationStatus.Status.INCONSISTENT_ATTRIBUTES;
        } else if (this.applicationStepTrackings.parallelStream()
                .anyMatch(stepTracking -> stepTracking.getStatus() == DocumentStatus.RETURNED_FOR_REVISION)) {
            newStatus = ApplicationStatus.Status.RETURNED_FOR_REVISION;
        } else if (this.applicationStepTrackings.parallelStream()
                .anyMatch(stepTracking -> stepTracking.getStatus() == DocumentStatus.PENDING_REVIEW)) {
            newStatus = ApplicationStatus.Status.PENDING_REVIEW;
        } else if (this.applicationStepTrackings.parallelStream()
                .allMatch(stepTracking -> stepTracking.getStatus() == DocumentStatus.DOCUMENTS_COMPLETED)) {
            newStatus = ApplicationStatus.Status.DOCUMENTS_COMPLETED;
        } else {
            newStatus = ApplicationStatus.Status.PENDING_REVIEW;
        }

        setApplicationStatusAndUpdate(newStatus);
    }

    public void changeSubmitDocumentStatusToSubmitDocumentPendingDocument() {
        setSubmitDocumentStatusAndUpdate(SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_DOCUMENT);
    }

    public void markAsConfirmApproveDocument() {
        this.confirmApproveDocument = true;
    }

    public boolean isStatusDraft() {
        return this.applicationStatus == ApplicationStatus.Status.DRAFT;
    }

    public boolean isStatusPendingReview() {
        return this.applicationStatus == ApplicationStatus.Status.PENDING_REVIEW;
    }

    public boolean isStatusReturnedForRevision() {
        return this.applicationStatus == ApplicationStatus.Status.RETURNED_FOR_REVISION;
    }

    public boolean isStatusDocumentCompleted() {
        return this.applicationStatus == ApplicationStatus.Status.DOCUMENTS_COMPLETED;
    }

    public boolean isStatusInconsistentAttributes() {
        return this.applicationStatus == ApplicationStatus.Status.INCONSISTENT_ATTRIBUTES;
    }

    public boolean isAvailableToEdit() {
        return (this.isStatusDraft() || this.isStatusReturnedForRevision() || this.isStatusInconsistentAttributes());
    }

    public boolean isBusinessTypeIsEmpty() {
        return (this.businessTypes.isEmpty() || this.subBusinessTypes.isEmpty()
                || this.techSector.toString().isBlank());
    }

    public void submitRegister() {
        setApplicationStatusAndUpdate(ApplicationStatus.Status.PENDING_REVIEW);
        setSubmittedAt(LocalDateTime.now());
    }

    /**
     * อัพเดท currentStatus อัตโนมัติจาก status ทั้ง 3 field
     * ควรเรียกใช้ทุกครั้งที่ status ใดๆ เปลี่ยน
     */
    public void updateCurrentStatus() {
        this.currentStatus = ApplicationStatus.OverallStatus.calculate(
                this.applicationStatus,
                this.submitDocumentStatus,
                this.disbursementStatus);
    }

    /**
     * Helper method สำหรับ set applicationStatus และอัพเดท currentStatus อัตโนมัติ
     * ใช้แทน setApplicationStatus() โดยตรงเมื่อต้องการให้อัพเดท currentStatus
     */
    public void setApplicationStatusAndUpdate(ApplicationStatus.Status applicationStatus) {
        ApplicationStatus.Status oldStatus = this.applicationStatus;
        this.applicationStatus = applicationStatus;
        if (oldStatus != applicationStatus) {
            this.updateCurrentStatus();
        }
    }

    /**
     * Helper method สำหรับ set submitDocumentStatus และอัพเดท currentStatus
     * อัตโนมัติ
     * ใช้แทน setSubmitDocumentStatus() โดยตรงเมื่อต้องการให้อัพเดท currentStatus
     */
    public void setSubmitDocumentStatusAndUpdate(ApplicationStatus.SubmitDocumentStatus submitDocumentStatus) {
        ApplicationStatus.SubmitDocumentStatus oldStatus = this.submitDocumentStatus;
        this.submitDocumentStatus = submitDocumentStatus;
        if (oldStatus != submitDocumentStatus) {
            this.updateCurrentStatus();
        }
    }

    /**
     * Helper method สำหรับ set disbursementStatus และอัพเดท currentStatus อัตโนมัติ
     * ใช้แทน setDisbursementStatus() โดยตรงเมื่อต้องการให้อัพเดท currentStatus
     */
    public void setDisbursementStatusAndUpdate(ApplicationStatus.DisbursementStatus disbursementStatus) {
        ApplicationStatus.DisbursementStatus oldStatus = this.disbursementStatus;
        this.disbursementStatus = disbursementStatus;
        if (oldStatus != disbursementStatus) {
            this.updateCurrentStatus();
        }
    }

    public void markAsDeleted(Long deletedBy) {
        this.setApplicationStatusAndUpdate(ApplicationStatus.Status.DELETED);

        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
    }

    public boolean isStageRegister() {
        return this.submitDocumentStatus == null;
    }

    public boolean isStageSubmitDocument() {
        return this.submitDocumentStatus != null
                && (this.submitDocumentStatus == SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_DOCUMENT ||
                        this.submitDocumentStatus == SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_REVIEW ||
                        this.submitDocumentStatus == SubmitDocumentStatus.SUBMIT_DOCUMENT_RETURNED_FOR_REVISION ||
                        this.submitDocumentStatus == SubmitDocumentStatus.SUBMIT_DOCUMENT_WITHDRAWN ||
                        this.submitDocumentStatus == SubmitDocumentStatus.SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL);
    }

    public boolean isStageContract() {
        return this.submitDocumentStatus != null
                && (this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_WAIR_FOR_SIGNOFF ||
                        this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_PENDING_REVIEW ||
                        this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_RETURNED_FOR_REVISION ||
                        this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_PASSED_REVIEW ||
                        this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_COMPLETED ||
                        this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_WITHDRAWN ||
                        this.submitDocumentStatus == SubmitDocumentStatus.CONTRACT_CONFIRM_WITHDRAWAL);
    }

}
