package th.or.bdi.fund.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.exception.base.BaseBadRequestException;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_project_types")
public class ProjectTypeJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String typeName;

    private String number;

    // Constructor for creating new project type
    private ProjectTypeJpa(String typeName) {
        if (typeName == null || typeName.isBlank()) {
            throw new BaseBadRequestException("Type name is required");
        }
        this.typeName = typeName;
    }

    // Factory method for creating new project type
    public static ProjectTypeJpa create(String typeName) {
        return new ProjectTypeJpa(typeName);
    }
}
