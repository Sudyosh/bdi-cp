package th.or.bdi.fund.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@Table(name = "fund_project_support_fund")
@AllArgsConstructor
@NoArgsConstructor
public class ProjectSupportFundJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalSupportAmount;

    @Column(nullable = false)
    private Integer maxApprovedProjects;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal maxSupportPerProject;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "projectSupportFund", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DisbursementScheduleJpa> disbursementSchedules;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public ProjectSupportFundJpa(Long id) {
        this.id = id;
    }

    public ProjectSupportFundJpa(ProjectJpa project, BigDecimal totalSupportAmount, Integer maxApprovedProjects,
            BigDecimal maxSupportPerProject, List<DisbursementScheduleJpa> disbursementSchedules) {
        this.project = project;
        this.totalSupportAmount = totalSupportAmount;
        this.maxApprovedProjects = maxApprovedProjects;
        this.maxSupportPerProject = maxSupportPerProject;
        this.disbursementSchedules = disbursementSchedules;
    }

    public static ProjectSupportFundJpa referenceOf(Long id) {
        return new ProjectSupportFundJpa(id);
    }

    public static ProjectSupportFundJpa create(ProjectJpa project, BigDecimal totalSupportAmount,
            Integer maxApprovedProjects, BigDecimal maxSupportPerProject,
            List<DisbursementScheduleJpa> disbursementSchedules) {
        return new ProjectSupportFundJpa(project, totalSupportAmount, maxApprovedProjects, maxSupportPerProject,
                disbursementSchedules);
    }
}
