package th.or.bdi.fund.domain.valueobject;

import java.math.BigDecimal;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class Budget {
    private final BigDecimal amount;

    public Budget(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BaseBadRequestException("Budget must be >= 0");
        }
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
