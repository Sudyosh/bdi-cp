package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class CommitteeType {
    public enum Type {
        REVIEW_COMMITTEE,
        WORKING_COMMITTEE,
        PROJECT_MANAGER,
        DIRECTOR_DEPARTMENT
    }

    private final Type value;

    private CommitteeType(Type value) {
        if (value == null) {
            throw new BaseBadRequestException("Committee type is required");
        }
        this.value = value;
    }

    // Factory methods for predefined committee types
    public static final CommitteeType REVIEW_COMMITTEE = new CommitteeType(Type.REVIEW_COMMITTEE);
    public static final CommitteeType WORKING_COMMITTEE = new CommitteeType(Type.WORKING_COMMITTEE);
    public static final CommitteeType PROJECT_MANAGER = new CommitteeType(Type.PROJECT_MANAGER);
    public static final CommitteeType DIRECTOR_DEPARTMENT = new CommitteeType(Type.DIRECTOR_DEPARTMENT);

    // Factory method for custom committee type
    public static CommitteeType of(String value) {
        return new CommitteeType(Type.valueOf(value));
    }

    // Business methods for permissions based on committee type
    public boolean hasPermissionDocReview() {
        return this.equals(WORKING_COMMITTEE) || this.equals(REVIEW_COMMITTEE) || this.equals(DIRECTOR_DEPARTMENT);
    }

    public boolean hasPermissionScheduleMeet() {
        return this.equals(WORKING_COMMITTEE) || this.equals(REVIEW_COMMITTEE) || this.equals(DIRECTOR_DEPARTMENT);
    }

    public boolean hasPermissionManageDoc() {
        return this.equals(WORKING_COMMITTEE) || this.equals(REVIEW_COMMITTEE) || this.equals(DIRECTOR_DEPARTMENT);
    }

    public boolean hasPermissionManageContract() {
        return this.equals(WORKING_COMMITTEE) || this.equals(REVIEW_COMMITTEE) || this.equals(DIRECTOR_DEPARTMENT);
    }

    public boolean hasPermissionRequestFund() {
        return this.equals(WORKING_COMMITTEE) || this.equals(REVIEW_COMMITTEE) || this.equals(DIRECTOR_DEPARTMENT);
    }

    // Type checking methods
    public boolean isReviewCommittee() {
        return this.equals(REVIEW_COMMITTEE);
    }

    public boolean isWorkingCommittee() {
        return this.equals(WORKING_COMMITTEE);
    }

    public boolean isProjectManager() {
        return this.equals(PROJECT_MANAGER);
    }

    // Get default permissions for this committee type
    public java.util.Set<ProjectPermission> getDefaultPermissions() {
        java.util.Set<ProjectPermission> permissions = new java.util.HashSet<>();

        if (hasPermissionDocReview()) {
            permissions.add(ProjectPermission.REVIEW_DOCUMENTS);
        }

        if (hasPermissionScheduleMeet()) {
            permissions.add(ProjectPermission.SCHEDULE_MEETINGS);
        }

        if (hasPermissionManageDoc()) {
            permissions.add(ProjectPermission.MANAGE_DOCUMENTS);
        }

        if (hasPermissionManageContract()) {
            permissions.add(ProjectPermission.MANAGE_CONTRACTS);
        }

        if (hasPermissionRequestFund()) {
            permissions.add(ProjectPermission.REQUEST_FUNDS);
        }

        return permissions;
    }

    // Getters
    public Type getValue() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        CommitteeType that = (CommitteeType) obj;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }

}
