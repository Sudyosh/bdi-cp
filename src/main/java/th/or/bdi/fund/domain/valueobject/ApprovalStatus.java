package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class ApprovalStatus {
    public enum Status {
        PENDING,
        APPROVED,
        APPROVED_WITH_CONDITION,
        REJECTED
    }

    private final Status value;

    private ApprovalStatus(Status value) {
        this.value = value;
    }

    // Factory methods for predefined approval statuses
    public static final ApprovalStatus PENDING = new ApprovalStatus(Status.PENDING);
    public static final ApprovalStatus APPROVED = new ApprovalStatus(Status.APPROVED);
    public static final ApprovalStatus APPROVED_WITH_CONDITION = new ApprovalStatus(Status.APPROVED_WITH_CONDITION);
    public static final ApprovalStatus REJECTED = new ApprovalStatus(Status.REJECTED);

    // Factory method for custom approval status
    public static ApprovalStatus of(String value) {
        if (value == null || value.isBlank()) {
            throw new BaseBadRequestException("error.approval.status.required");
        }
        try {
            Status normalized = Status.valueOf(value.trim().toUpperCase());
            return switch (normalized) {
                case PENDING -> PENDING;
                case APPROVED -> APPROVED;
                case APPROVED_WITH_CONDITION -> APPROVED_WITH_CONDITION;
                case REJECTED -> REJECTED;
            };
        } catch (IllegalArgumentException e) {
            throw new BaseBadRequestException(
                    "error.approval.status.allowed");
        }
    }

    // Business methods
    public boolean isPending() {
        return this == PENDING;
    }

    public boolean isApproved() {
        return this == APPROVED || this == APPROVED_WITH_CONDITION;
    }

    public boolean isRejected() {
        return this == REJECTED;
    }

    public boolean needsAction() {
        return this == PENDING;
    }

    public boolean isFinal() {
        return this == APPROVED || this == APPROVED_WITH_CONDITION || this == REJECTED;
    }

    public boolean canTransitionTo(ApprovalStatus newStatus) {
        if (this == PENDING) {
            return newStatus == APPROVED || newStatus == APPROVED_WITH_CONDITION || newStatus == REJECTED;
        }
        return false; // Once approved/rejected, cannot change
    }

    // Getters
    public Status getValue() {
        return value;
    }

}
