package th.or.bdi.fund.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bdi_acc_company_member")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BDIAccCompanyMemberJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private BDIAccCompanyJpa company;

    @Column(name = "user_id", columnDefinition = "tinyint")
    private Integer userId;

    private String memberType;

    private String position;

    private String param;

    @Column(name = "status", columnDefinition = "tinyint")
    private Integer status;

    @Column(name = "request_waiting", columnDefinition = "tinyint")
    private Integer requestWaiting;

    private String distributor;

    @Column(name = "created", columnDefinition = "varchar(20)")
    private String created;

}
