package th.or.bdi.fund.entity;

import java.math.BigDecimal;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.Budget;
import th.or.bdi.fund.domain.valueobject.Capacity;
import th.or.bdi.fund.domain.valueobject.DateRange;
import th.or.bdi.fund.domain.valueobject.OrganizationCodeEnum;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.NotificationResultStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStep;
import th.or.bdi.fund.exception.base.BaseBadRequestException;

@Slf4j
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_projects")
public class ProjectJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "project_type_id", nullable = false)
    private ProjectTypeJpa projectType;

    @Column(name = "organization_code", length = 10, nullable = false)
    private String organizationCode;

    @Column(name = "project_code", length = 20, unique = true)
    private String projectCode;

    private Integer fiscalYear;

    private String projectFullName;
    private String projectShortName;
    private String description;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private Integer totalQuota;
    private BigDecimal budget;

    @Enumerated(EnumType.STRING)
    private ProjectStatus.Status status;

    @Enumerated(EnumType.STRING)
    private ProjectStatus.VotingAgendaStatus votingAgendaStatus;

    @Enumerated(EnumType.STRING)
    private ProjectStatus.NotificationResultStatus notificationResultStatus;

    @Enumerated(EnumType.STRING)
    private ProjectStatus.ContractStatus contractStatus;

    @Enumerated(EnumType.STRING)
    private ProjectStep.Step step;

    private LocalDateTime scheduledPublishAt;

    @ManyToOne
    @JoinColumn(name = "cover_image_file_id")
    private FileUploadJobJpa coverImage;

    @ManyToMany
    @JoinTable(name = "fund_project_map_registration_mode", joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "mode_id"))
    private Set<ProjectRegistrationModeJpa> projectRegistrationModes = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectDocumentJpa> projectDocuments = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectCommitteeJpa> projectCommittees = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectDynamicFieldJpa> projectDynamicFields = new HashSet<>();

    @OneToOne(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProjectSupportFundJpa projectSupportFund;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectMapExpenseCategoryJpa> projectMapExpenseCategories = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GrantApplicationJpa> grantApplications = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<VotingAgendaItemJpa> votingAgendaItems = new HashSet<>();

    private LocalDateTime createdAt;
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

    public ProjectJpa(Integer id) {
        this.id = id;
    }

    public static ProjectJpa referenceOf(Integer id) {
        return new ProjectJpa(id);
    }

    public ProjectJpa(ProjectTypeJpa projectType,
            OrganizationCodeEnum organizationCode,
            String projectCode,
            Integer fiscalYear,
            String projectFullName,
            String projectShortName,
            String description,
            DateRange dateRange,
            Capacity capacity,
            Budget budget,
            ProjectStatus.Status status,
            LocalDateTime scheduledPublishAt,
            FileUploadJobJpa coverImage) {

        // Validation Rules (Domain Invariant)
        if (projectType == null)
            throw new BaseBadRequestException("error.project.type.required");
        if (projectFullName == null || projectFullName.isBlank())
            throw new BaseBadRequestException("error.project.fullname.required");
        if (projectShortName == null || projectShortName.isBlank())
            throw new BaseBadRequestException("error.project.shortname.required");

        this.projectType = projectType;
        this.organizationCode = organizationCode.toString();
        this.projectCode = projectCode;
        this.fiscalYear = fiscalYear;
        this.projectFullName = projectFullName;
        this.projectShortName = projectShortName;
        this.description = description;
        this.startDate = dateRange.getStart();
        this.endDate = dateRange.getEnd();
        this.totalQuota = capacity.getValue();
        this.budget = budget.getAmount();
        this.status = status;

        this.scheduledPublishAt = scheduledPublishAt;
        this.coverImage = coverImage == null ? null : FileUploadJobJpa.referenceOf(coverImage.getId());

    }

    // State transition methods (business invariant)
    public void open() {
        if (this.status != ProjectStatus.Status.DRAFT) {
            throw new IllegalStateException("Only DRAFT projects can be opened");
        }
        if (LocalDateTime.now().isAfter(endDate)) {
            throw new IllegalStateException("Cannot open project after end date");
        }
        this.status = ProjectStatus.Status.OPEN;
        this.step = ProjectStep.Step.REGISTRATION_OPEN;
    }

    public void close() {
        if (this.status != ProjectStatus.Status.OPEN && this.status != ProjectStatus.Status.FULL) {
            throw new IllegalStateException("Only OPEN or FULL projects can be closed");
        }
        this.status = ProjectStatus.Status.CLOSED;
        this.step = ProjectStep.Step.PROJECT_CLOSED;
    }

    public void delete() {
        this.status = ProjectStatus.Status.DELETED;
        this.updatedAt = LocalDateTime.now();
    }

    // Derive status from publish status and schedule
    public void updateStepFromStatus() {

        // Draft always maps to DRAFT
        if (this.status == ProjectStatus.Status.DRAFT) {
            this.step = ProjectStep.Step.NONE;
            return;
        }

        LocalDateTime now = LocalDateTime.now().plusMinutes(1); // plus 1 minute to avoid race condition

        if (this.scheduledPublishAt != null && this.scheduledPublishAt.isBefore(now)) {
            this.status = ProjectStatus.Status.OPEN;
            this.step = ProjectStep.Step.REGISTRATION_OPEN;
            return;
        } else {
            this.status = ProjectStatus.Status.WAITING_FOR_REGISTRATION;
            this.step = ProjectStep.Step.NONE;
        }
        return;
    }

    public void changeVotingAgendaStatus() {
        // หาสถานะแรกที่เจอตามลำดับความสำคัญ (priority order)
        // ลำดับความสำคัญ: CANCELLED > NOT_CERTIFIED > PENDING_VOTING >
        // WAITING_FOR_MEETING >
        // PENDING_CERTIFICATION > APPOINTMENT_COMPLETED > CERTIFICATION_COMPLETED >
        // WAITING_FOR_APPOINTMENT

        VotingAgendaStatus foundStatus = null;

        for (VotingAgendaItemJpa va : this.votingAgendaItems) {
            // ตรวจสอบตามลำดับความสำคัญ (priority order)
            if (va.isStatusCancelled()) {
                foundStatus = VotingAgendaStatus.CANCELLED;
            } else if (foundStatus == null && va.isStatusNotCertified()) {
                foundStatus = VotingAgendaStatus.NOT_CERTIFIED;
            } else if (foundStatus == null && va.isStatusPendingVoting()) {
                foundStatus = VotingAgendaStatus.PENDING_VOTING;
            } else if (foundStatus == null && va.isStatusWaitingForMeeting()) {
                foundStatus = VotingAgendaStatus.WAITING_FOR_MEETING;
            } else if (foundStatus == null && va.isStatusPendingCertification()) {
                foundStatus = VotingAgendaStatus.PENDING_CERTIFICATION;
            } else if (foundStatus == null && va.isStatusAppointmentCompleted()) {
                foundStatus = VotingAgendaStatus.APPOINTMENT_COMPLETED;
            } else if (foundStatus == null && va.isStatusCertificationCompleted()) {
                foundStatus = VotingAgendaStatus.CERTIFICATION_COMPLETED;
            }
        }

        // ตั้งค่าสถานะที่เจอ หรือ default status
        this.votingAgendaStatus = foundStatus != null
                ? foundStatus
                : VotingAgendaStatus.WAITING_FOR_APPOINTMENT;
    }

    public void changeNotificationResultStatusToWaitForEsarabun() {
        this.notificationResultStatus = NotificationResultStatus.WAIT_FOR_ESARABUN;
    }

    public void changeNotificationResultStatusToWaitForSignoff() {
        this.notificationResultStatus = NotificationResultStatus.WAIT_FOR_SIGNOFF;
    }

    public void changeNotificationResultStatusToSignoffCompleted() {
        this.notificationResultStatus = NotificationResultStatus.SIGNOFF_COMPLETED;
    }

    public void changeNotificationResultStatusToCancelled() {
        this.notificationResultStatus = NotificationResultStatus.CANCELLED;
    }

    public boolean isVotingAgendaStatusCertificationCompleted() {
        this.votingAgendaItems.stream().anyMatch(va -> va.isStatusCertificationCompleted());
        return this.votingAgendaItems.stream().anyMatch(va -> va.isStatusCertificationCompleted());
    }

    public boolean isAvailableRegister() {
        return (this.status == ProjectStatus.Status.OPEN && this.step == ProjectStep.Step.REGISTRATION_OPEN);
    }

    public boolean isAvailableEdit() {
        return (this.status == ProjectStatus.Status.CLOSED && this.step == ProjectStep.Step.PENDING_REVIEW);
    }

}
