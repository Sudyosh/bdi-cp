package th.or.bdi.fund.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fund_project_map_expense_categories")
public class ProjectMapExpenseCategoryJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_category_id", nullable = false)
    private ExpenseCategoryJpa category;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal supportPerCategoryPercent;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal maxSupportAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal bdiSupportPercent;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public ProjectMapExpenseCategoryJpa(ProjectJpa project, ExpenseCategoryJpa category,
            BigDecimal supportPerCategoryPercent, BigDecimal maxSupportAmount, BigDecimal bdiSupportPercent) {
        this.project = project;
        this.category = category;
        this.supportPerCategoryPercent = supportPerCategoryPercent;
        this.maxSupportAmount = maxSupportAmount;
        this.bdiSupportPercent = bdiSupportPercent;
    }

    public static ProjectMapExpenseCategoryJpa create(ProjectJpa project, ExpenseCategoryJpa category,
            BigDecimal supportPerCategoryPercent, BigDecimal maxSupportAmount, BigDecimal bdiSupportPercent) {
        return new ProjectMapExpenseCategoryJpa(project, category, supportPerCategoryPercent, maxSupportAmount,
                bdiSupportPercent);
    }

}
