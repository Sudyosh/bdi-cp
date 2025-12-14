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

@Entity
@Table(name = "bdi_acc_company")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BDIAccCompanyJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String taxId;

    @Column(name = "type", columnDefinition = "tinyint")
    private Integer type;

    private String companyNameTh;

    private String companyName;

    // tinyint
    @Column(name = "company_status", columnDefinition = "tinyint")
    private Integer companyStatus;

    @Column(name = "register_date", columnDefinition = "varchar(20)")
    private String registerDate;

    private String typeofService;

    private String subtypeofService;

    private String additionalInfo;

    private String location;

    private String city;

    private String district;

    private String subdistrict;

    private String zip;

    private String country;

    @Column(name = "status", columnDefinition = "tinyint")
    private Integer status;

    private String website;

    private String officeNumber;

    private String phoneNumber;

    private String faxNumber;

    @Column(name = "is_tech", columnDefinition = "tinyint")
    private Boolean isTech;

    private String typeofServiceNonTech;

    private String typeofServiceNonTechOtherName;

    private String subtypeofServiceNonTech;

    private Double registerCapital;

    private String oldTaxId;

    private String objective;

    private String financeYearLatestRecord;

    @Column(name = "is_verified", columnDefinition = "tinyint")
    private Boolean isVerified;

}
