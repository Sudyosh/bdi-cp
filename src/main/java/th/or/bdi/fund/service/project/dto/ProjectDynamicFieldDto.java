package th.or.bdi.fund.service.project.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.FieldOptions;
import th.or.bdi.fund.domain.valueobject.FormSection;
import th.or.bdi.fund.entity.FileUploadJobJpa;

public final class ProjectDynamicFieldDto {
    private ProjectDynamicFieldDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class ProjectDynamicFieldRequest {
        Long id;

        @NotBlank(message = "error.dynamic_form.field_name.required")
        @Size(max = 100, message = "error.dynamic_form.field_name.max")
        String fieldName;

        @NotBlank(message = "error.dynamic_form.field_label.required")
        @Size(max = 255, message = "error.dynamic_form.field_label.max")
        String fieldLabel;

        @NotNull(message = "error.dynamic_form.field_type.required")
        String fieldType;

        @JsonProperty("fieldOptions")
        @JsonDeserialize(using = FieldOptions.Option.ListDeserializer.class)
        List<FieldOptions.Option> fieldOptions;

        @NotNull(message = "error.dynamic_form.is_required.required")
        boolean isRequired;

        String validationRules; // JSON string

        @NotNull(message = "error.display_order.required")
        @Min(value = 0, message = "error.display_order.min_zero")
        Integer displayOrder;

        FormSection formSection;

        Long exampleFileId;
    }

    @Getter
    @Setter
    @Builder
    public static class ProjectDynamicFieldResponse {
        Long id;
        String fieldName;
        String fieldLabel;
        String fieldType;
        @JsonDeserialize(using = FieldOptions.Option.ListDeserializer.class)
        List<FieldOptions.Option> fieldOptions;
        boolean isRequired;
        String validationRules;
        Integer displayOrder;
        String formSection;
        FileUploadJobJpa exampleFile;

        @Builder.Default
        String answerText = null;

        @Builder.Default
        FileUploadJobJpa answerFile = null;
    }

}
