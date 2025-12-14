package th.or.bdi.fund.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "fund_project_registration_modes")
public class ProjectRegistrationModeJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mode_name_en", length = 100, nullable = false)
    private String modeNameEN;
    @Column(name = "mode_name_th", length = 100, nullable = false)
    private String modeNameTH;

    @ManyToMany(mappedBy = "projectRegistrationModes")
    private Set<ProjectJpa> projects = new HashSet<>();

}
