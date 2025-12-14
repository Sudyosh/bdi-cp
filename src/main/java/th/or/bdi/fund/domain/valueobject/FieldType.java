package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class FieldType {
    private final String value;

    private FieldType(String value) {
        if (value == null || value.isBlank()) {
            throw new BaseBadRequestException("error.field.type.required");
        }
        this.value = value;
    }

    // Factory methods for predefined field types
    public static final FieldType TEXT = new FieldType("TEXT");
    public static final FieldType TEXTAREA = new FieldType("TEXTAREA");
    public static final FieldType NUMBER = new FieldType("NUMBER");
    public static final FieldType DATE = new FieldType("DATE");
    public static final FieldType TIME = new FieldType("TIME");
    public static final FieldType SELECT = new FieldType("SELECT");
    public static final FieldType MULTI_SELECT = new FieldType("MULTI_SELECT");
    public static final FieldType CHECKBOX = new FieldType("CHECKBOX");
    public static final FieldType RADIO = new FieldType("RADIO");
    public static final FieldType FILE = new FieldType("FILE");

    // Factory method for custom field type
    public static FieldType of(String value) {
        return new FieldType(value);
    }

    // Business methods
    public boolean isTextBased() {
        return this == TEXT || this == TEXTAREA;
    }

    public boolean isNumeric() {
        return this == NUMBER;
    }

    public boolean isDateBased() {
        return this == DATE;
    }

    public boolean isSelectionBased() {
        return this == SELECT || this == MULTI_SELECT || this == CHECKBOX || this == RADIO;
    }

    public boolean isFileBased() {
        return this == FILE;
    }

    public boolean requiresOptions() {
        return this == SELECT || this == MULTI_SELECT || this == RADIO;
    }

    public boolean isMultipleChoice() {
        return this == MULTI_SELECT || this == CHECKBOX;
    }

    public boolean isSingleChoice() {
        return this == SELECT || this == RADIO;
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
        FieldType that = (FieldType) obj;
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
