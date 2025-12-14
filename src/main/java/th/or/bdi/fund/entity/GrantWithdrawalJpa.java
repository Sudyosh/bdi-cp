package th.or.bdi.fund.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import th.or.bdi.fund.domain.valueobject.WithdrawalStatus;

@Getter
@Setter
@Entity
@Table(name = "fund_grant_withdrawal")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrantWithdrawalJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "grant_application_id", nullable = false)
    private GrantApplicationJpa grantApplication;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    private WithdrawalStatus status;

    @ManyToOne
    @JoinColumn(name = "approved_by", nullable = true)
    private BDIUserJpa approvedBy;

    private LocalDateTime approvedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
