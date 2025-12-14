package th.or.bdi.fund.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Embeddable
public class SignatureLog {

    @ManyToOne
    @JoinColumn(name = "signature_id", nullable = false)
    private SignatureJpa signature;

    @Column(name = "signed_date", nullable = false)
    private LocalDate signedDate;
}
