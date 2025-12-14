package th.or.bdi.fund.service.project.mapper;

import th.or.bdi.fund.domain.valueobject.FieldOptions;
import th.or.bdi.fund.domain.valueobject.FieldType;
import th.or.bdi.fund.entity.ApplicationFormAnswersJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.ProjectDynamicFieldJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldRequest;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldResponse;

public class ProjectDynamicFieldMapper {
        public static void applyToExisting(ProjectDynamicFieldJpa existing, ProjectDynamicFieldRequest form,
                        FileUploadJobJpa file) {
                if (existing == null)
                        return;
                existing.setFieldName(form.getFieldName());
                existing.setFieldLabel(form.getFieldLabel());
                existing.setFieldType(form.getFieldType());
                existing.setFieldOptions(form.getFieldOptions() != null
                                ? FieldOptions.createOptions(form.getFieldOptions()).getValue()
                                : null);
                existing.setRequired(form.isRequired());
                existing.setValidationRules(form.getValidationRules());
                existing.setDisplayOrder(form.getDisplayOrder());
                existing.setFormSection(form.getFormSection().toString());
                existing.setExampleFile(file);
        }

        public static ProjectDynamicFieldJpa mapToJpa(Integer projectId, ProjectDynamicFieldRequest form,
                        FileUploadJobJpa exampleFile) {
                return ProjectDynamicFieldJpa.create(
                                ProjectJpa.referenceOf(projectId),
                                form.getFieldName(),
                                form.getFieldLabel(),
                                FieldType.of(form.getFieldType()), // แปลง String เป็น FieldType
                                form.getFieldOptions() != null
                                                ? FieldOptions.createOptions(form.getFieldOptions()).getValue()
                                                : null,
                                form.isRequired(),
                                form.getValidationRules(),
                                form.getDisplayOrder(),
                                form.getFormSection().toString(),
                                exampleFile);
        }

        public static ProjectDynamicFieldResponse mapToResponse(ProjectDynamicFieldJpa f) {
                return ProjectDynamicFieldResponse.builder()
                                .id(f.getId())
                                .fieldName(f.getFieldName())
                                .fieldLabel(f.getFieldLabel())
                                .fieldType(f.getFieldType().toString())
                                .fieldOptions(f.getFieldOptions() != null ? f.getFieldOptions().getOptions() : null)
                                .isRequired(f.isRequired())
                                .validationRules(f.getValidationRules())
                                .displayOrder(f.getDisplayOrder())
                                .formSection(f.getFormSection())
                                .exampleFile(f.getExampleFile())
                                .build();
        }

        public static ProjectDynamicFieldResponse mapToResponse(ProjectDynamicFieldJpa f, FileUploadJobJpa answerFile) {
                return ProjectDynamicFieldResponse.builder()
                                .id(f.getId())
                                .fieldName(f.getFieldName())
                                .fieldLabel(f.getFieldLabel())
                                .fieldType(f.getFieldType().toString())
                                .fieldOptions(f.getFieldOptions() != null ? f.getFieldOptions().getOptions() : null)
                                .isRequired(f.isRequired())
                                .validationRules(f.getValidationRules())
                                .displayOrder(f.getDisplayOrder())
                                .formSection(f.getFormSection())
                                .exampleFile(f.getExampleFile())
                                .answerFile(answerFile)
                                .build();
        }

        public static ProjectDynamicFieldResponse mapToResponse(ApplicationFormAnswersJpa answer) {
                return ProjectDynamicFieldResponse.builder()
                                .id(answer.getField().getId())
                                .fieldName(answer.getField().getFieldName())
                                .fieldLabel(answer.getField().getFieldLabel())
                                .fieldType(answer.getField().getFieldType().toString())
                                .fieldOptions(answer.getField().getFieldOptions() != null
                                                ? answer.getField().getFieldOptions().getOptions()
                                                : null)
                                .isRequired(answer.getField().isRequired())
                                .validationRules(answer.getField().getValidationRules())
                                .displayOrder(answer.getField().getDisplayOrder())
                                .formSection(answer.getField().getFormSection())
                                .exampleFile(answer.getField().getExampleFile())
                                .answerText(answer.getAnswerText())
                                .build();
        }

}
