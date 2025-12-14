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

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bdi_acc_industry_type")
public class BDIAccIndustryTypeJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String type;

    public static BDIAccIndustryTypeJpa referenceOf(int id) {
        return new BDIAccIndustryTypeJpa(id);
    }

    private BDIAccIndustryTypeJpa(int id) {
        this.id = id;
    }

}
