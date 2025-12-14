package th.or.bdi.fund.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fund_grant_disbursement_installments")
@Entity
public class GrantDisbursementInstallmentJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deliver_date", nullable = false)
    private LocalDate deliverDate;

    @Column(name = "total_support_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalSupportAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disbursement_plan_id", nullable = false)
    private GrantDisbursementPlanJpa disbursementPlan;

    @Builder.Default
    @OneToMany(mappedBy = "installment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrantDisbursementSubCategoryJpa> subCategories = new ArrayList<>();

    /**
     * ดึง expense categories ทั้งหมดจาก subCategories
     * ใช้เพื่อความสะดวกในการดึงข้อมูล expense categories ที่เกี่ยวข้องกับ
     * installment นี้
     */
    public List<ProjectMapExpenseCategoryJpa> getExpenseCategories() {
        return subCategories.stream()
                .map(GrantDisbursementSubCategoryJpa::getExpenseCategory)
                .distinct()
                .toList();
    }

    /**
     * ดึง subCategories ที่เป็นของ expenseCategory นี้
     */
    public List<GrantDisbursementSubCategoryJpa> getSubCategoriesByExpenseCategory(
            ProjectMapExpenseCategoryJpa expenseCategory) {
        return subCategories.stream()
                .filter(subCat -> subCat.getExpenseCategory().getId().equals(expenseCategory.getId()))
                .toList();
    }

    public void addSubCategory(GrantDisbursementSubCategoryJpa subCategory) {
        if (subCategory == null) {
            return;
        }
        subCategory.setInstallment(this);
        this.subCategories.add(subCategory);
    }
}
