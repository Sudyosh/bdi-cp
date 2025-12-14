package th.or.bdi.fund.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "fund_expense_categories")
public class ExpenseCategoryJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private boolean isDeleted;

    @jakarta.validation.constraints.Max(100)
    private double bdiSupportPercent;

    public ExpenseCategoryJpa(Long id) {
        this.id = id;
    }

    public static ExpenseCategoryJpa referenceOf(Long id) {
        return new ExpenseCategoryJpa(id);
    }

}
