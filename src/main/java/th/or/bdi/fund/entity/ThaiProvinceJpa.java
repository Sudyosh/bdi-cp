package th.or.bdi.fund.entity;

import jakarta.persistence.Column;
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
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fund_thai_provinces")
public class ThaiProvinceJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name_th", length = 100, nullable = false)
    private String nameTH;

    @Column(name = "name_en", length = 100, nullable = false)
    private String nameEN;

    @Column(name = "region", length = 50, nullable = false)
    private String region;

}
