package th.or.bdi.fund.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.FieldOptions;
import th.or.bdi.fund.domain.valueobject.FieldType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_project_dynamic_fields")
public class ProjectDynamicFieldJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    private String fieldName;
    private String fieldLabel;

    private String fieldType;

    private String fieldOptions;
    private boolean isRequired;
    private String validationRules;
    private Integer displayOrder;
    private String formSection;

    public ProjectDynamicFieldJpa(ProjectJpa project, String fieldName, String fieldLabel, String fieldType,
            String fieldOptions, boolean isRequired, String validationRules, Integer displayOrder, String formSection,
            FileUploadJobJpa exampleFile) {
        this.project = project;
        this.fieldName = fieldName;
        this.fieldLabel = fieldLabel;
        this.fieldType = fieldType;
        this.fieldOptions = fieldOptions;
        this.isRequired = isRequired;
        this.validationRules = validationRules;
        this.displayOrder = displayOrder;
        this.formSection = formSection;
        this.exampleFile = exampleFile;
    }

    @OneToOne
    @JoinColumn(name = "example_file_id")
    private FileUploadJobJpa exampleFile;

    public FieldOptions getFieldOptions() {
        return FieldOptions.of(fieldOptions);
    }

    public static ProjectDynamicFieldJpa create(ProjectJpa project, String fieldName, String fieldLabel,
            FieldType fieldType, String fieldOptions, boolean isRequired, String validationRules, Integer displayOrder,
            String formSection, FileUploadJobJpa exampleFile) {
        return new ProjectDynamicFieldJpa(project, fieldName, fieldLabel, fieldType.toString(), fieldOptions,
                isRequired,
                validationRules, displayOrder, formSection, exampleFile);
    }

}
