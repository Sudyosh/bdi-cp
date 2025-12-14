package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public enum CriteriaLevel {
    PARENT("parent"),
    CHILDREN("children");

    private final String value;

    CriteriaLevel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Creates CriteriaLevel from string value.
     * 
     * @param value the string value ("parent" or "children")
     * @return CriteriaLevel enum
     * @throws BaseBadRequestException if value is not "parent" or "children"
     */
    public static CriteriaLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            return CHILDREN; // default value
        }

        String normalized = value.trim().toLowerCase();
        for (CriteriaLevel level : CriteriaLevel.values()) {
            if (level.value.equals(normalized)) {
                return level;
            }
        }

        throw new BaseBadRequestException("error.criteria_level.invalid");
    }
}
