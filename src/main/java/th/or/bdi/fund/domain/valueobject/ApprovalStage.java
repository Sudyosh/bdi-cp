package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class ApprovalStage {
    private final String value;

    private ApprovalStage(String value) {
        if (value == null || value.isBlank()) {
            throw new BaseBadRequestException("Approval stage is required");
        }
        this.value = value;
    }

    // Factory methods for predefined approval stages
    public static final ApprovalStage REVIEW = new ApprovalStage("REVIEW");
    public static final ApprovalStage SELECTION = new ApprovalStage("SELECTION");
    public static final ApprovalStage LEGAL = new ApprovalStage("LEGAL");

    // Factory method for custom approval stage
    public static ApprovalStage of(String value) {
        return new ApprovalStage(value);
    }

    // Business methods
    public boolean isReview() {
        return this == REVIEW;
    }

    public boolean isSelection() {
        return this == SELECTION;
    }

    public boolean isLegal() {
        return this == LEGAL;
    }

    public boolean requiresLegalApproval() {
        return this == LEGAL;
    }

    public boolean isInitialStage() {
        return this == REVIEW;
    }

    public boolean isFinalStage() {
        return this == LEGAL;
    }

    public ApprovalStage getNextStage() {
        if (this == REVIEW)
            return SELECTION;
        if (this == SELECTION)
            return LEGAL;
        return null; // LEGAL is the final stage
    }

    // Getters
    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        ApprovalStage that = (ApprovalStage) obj;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
