package th.or.bdi.fund.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "fund_application_documents")
public class ApplicationDocumentJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "grant_application_id", nullable = false)
    private GrantApplicationJpa grantApplication;

    @ManyToOne
    @JoinColumn(name = "field_id", nullable = false)
    private ProjectDynamicFieldJpa field;

    @ManyToOne
    @JoinColumn(name = "file_id")
    private FileUploadJobJpa file;
}
