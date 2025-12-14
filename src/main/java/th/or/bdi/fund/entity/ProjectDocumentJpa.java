package th.or.bdi.fund.entity;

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
import th.or.bdi.fund.exception.base.BaseBadRequestException;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_project_documents")
public class ProjectDocumentJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    private String documentName;
    private String description;

    @ManyToOne
    @JoinColumn(name = "file_id")
    private FileUploadJobJpa file;

    private Integer displayOrder;

    private ProjectDocumentJpa(String documentName, String description, FileUploadJobJpa file, ProjectJpa project,
            Integer displayOrder) {
        if (documentName == null || documentName.isBlank()) {
            throw new BaseBadRequestException("Document name is required");
        }
        if (displayOrder != null && displayOrder < 0) {
            throw new BaseBadRequestException("Display order must be >= 0");
        }
        this.documentName = documentName;
        this.description = description;
        this.file = file;
        this.project = project;
        this.displayOrder = displayOrder;
    }

    public static ProjectDocumentJpa create(String documentName, String description, FileUploadJobJpa file,
            ProjectJpa project, Integer displayOrder) {
        return new ProjectDocumentJpa(documentName, description, file, project, displayOrder);
    }
}
