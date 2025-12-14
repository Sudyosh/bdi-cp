package th.or.bdi.fund.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "fund_disbursement_schedule")
public class DisbursementScheduleJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "support_fund_id", nullable = false)
    private ProjectSupportFundJpa projectSupportFund;

    @Column(nullable = false)
    private Integer installmentNo;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percent;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal maxAmount;

    @Column(nullable = false)
    private String exampleFileName;

    @ManyToOne()
    @JoinColumn(name = "example_file_id", nullable = false)
    private FileUploadJobJpa exampleFile;

    private LocalDate dueDate;

    public static DisbursementScheduleJpa create(ProjectSupportFundJpa projectSupportFund, Integer installmentNo,
            BigDecimal percent, BigDecimal maxAmount, String exampleFileName, FileUploadJobJpa exampleFile) {
        return DisbursementScheduleJpa.builder()
                .projectSupportFund(projectSupportFund)
                .installmentNo(installmentNo)
                .percent(percent)
                .maxAmount(maxAmount)
                .exampleFile(exampleFile)
                .exampleFileName(exampleFileName)
                .build();
    }
}
