package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public enum FormSection {
    LEGAL_ENTITY,
    INDIVIDUAL,
    LEGAL_ENTITY_DOCUMENT,
    INDIVIDUAL_DOCUMENT,
    PROJECT_PROGRESS_REPORT,
    PROJECT_CLOSURE_APPROVAL;

    public static FormSection from(String value) {
        if (value == null || value.isBlank()) {
            throw new BaseBadRequestException("formSection is required");
        }
        try {
            return FormSection.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new BaseBadRequestException("Invalid formSection: " + value +
                    " (e.g., \"LEGAL_ENTITY\", \"INDIVIDUAL\", \"LEGAL_ENTITY_DOCUMENT\", \"INDIVIDUAL_DOCUMENT\", \"PROJECT_PROGRESS_REPORT\", \"PROJECT_CLOSURE_APPROVAL\")");
        }
    }
}
