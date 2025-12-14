package th.or.bdi.fund.entity;

import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.CommitteeType;
import th.or.bdi.fund.domain.valueobject.ProjectPermission;
import th.or.bdi.fund.exception.base.BaseBadRequestException;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_project_committees")
public class ProjectCommitteeJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private BDIUserJpa user;

    @Column(name = "committee_type", nullable = false, length = 50)
    private String committeeType;

    private boolean permissionDocReview;

    private boolean permissionScheduleMeet;

    private boolean permissionManageDoc;

    private boolean permissionManageContract;

    private boolean permissionRequestFund;

    private LocalDateTime assignedAt;

    private ProjectCommitteeJpa(ProjectJpa project, BDIUserJpa user, String committeeType) {
        if (project == null) {
            throw new BaseBadRequestException("Project is required");
        }
        if (user == null) {
            throw new BaseBadRequestException("User is required");
        }
        if (committeeType == null || committeeType.trim().isEmpty()) {
            throw new BaseBadRequestException("Committee type is required");
        }
        this.project = project;
        this.user = user;
        this.committeeType = committeeType;
        this.assignedAt = LocalDateTime.now();

    }

    // Factory method for creating new committee with custom permissions
    public static ProjectCommitteeJpa create(ProjectJpa project, BDIUserJpa user, CommitteeType committeeType,
            Set<ProjectPermission> permissions) {
        ProjectCommitteeJpa committee = new ProjectCommitteeJpa(project, user, committeeType.toString());
        if (committeeType.isReviewCommittee()) {
            committee.setDefaultPermissions();
        }
        if (committeeType.isWorkingCommittee()) {
            committee.setDefaultPermissions();
        }
        if (committeeType.isProjectManager()) {
            committee.setPermissions(permissions);
        }

        return committee;
    }

    // Factory method for creating new committee with default permissions from
    // committee type
    public static ProjectCommitteeJpa createWithDefaultPermissions(ProjectJpa project, BDIUserJpa user,
            CommitteeType committeeType) {
        ProjectCommitteeJpa committee = new ProjectCommitteeJpa(project, user, committeeType.toString());
        committee.setDefaultPermissions();
        return committee;
    }

    // Helper methods to get permissions as Set
    public java.util.Set<ProjectPermission> getPermissions() {
        java.util.Set<ProjectPermission> permissions = new java.util.HashSet<>();
        if (permissionDocReview)
            permissions.add(ProjectPermission.REVIEW_DOCUMENTS);
        if (permissionScheduleMeet)
            permissions.add(ProjectPermission.SCHEDULE_MEETINGS);
        if (permissionManageDoc)
            permissions.add(ProjectPermission.MANAGE_DOCUMENTS);
        if (permissionManageContract)
            permissions.add(ProjectPermission.MANAGE_CONTRACTS);
        if (permissionRequestFund)
            permissions.add(ProjectPermission.REQUEST_FUNDS);
        return permissions;
    }

    // Helper methods to set permissions from Set
    public void setPermissions(java.util.Set<ProjectPermission> permissions) {
        this.permissionDocReview = permissions != null && permissions.contains(ProjectPermission.REVIEW_DOCUMENTS);
        this.permissionScheduleMeet = permissions != null && permissions.contains(ProjectPermission.SCHEDULE_MEETINGS);
        this.permissionManageDoc = permissions != null && permissions.contains(ProjectPermission.MANAGE_DOCUMENTS);
        this.permissionManageContract = permissions != null && permissions.contains(ProjectPermission.MANAGE_CONTRACTS);
        this.permissionRequestFund = permissions != null && permissions.contains(ProjectPermission.REQUEST_FUNDS);
    }

    // Method to reset permissions to default based on committee type
    public void setDefaultPermissions() {
        CommitteeType committeeTypeObj = CommitteeType.of(committeeType);
        this.permissionDocReview = committeeTypeObj.hasPermissionDocReview();
        this.permissionScheduleMeet = committeeTypeObj.hasPermissionScheduleMeet();
        this.permissionManageDoc = committeeTypeObj.hasPermissionManageDoc();
        this.permissionManageContract = committeeTypeObj.hasPermissionManageContract();
        this.permissionRequestFund = committeeTypeObj.hasPermissionRequestFund();
    }
}
