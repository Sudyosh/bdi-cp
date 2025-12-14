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
@Table(name = "bdi_acc_business_type")
public class BDIAccBusinessTypeJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String type;

    public static BDIAccBusinessTypeJpa referenceOf(int id) {
        return new BDIAccBusinessTypeJpa(id);
    }

    private BDIAccBusinessTypeJpa(int id) {
        this.id = id;
    }

}
