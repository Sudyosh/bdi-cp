package th.or.bdi.fund.domain.valueobject;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class Capacity {
    private final Integer value;

    public Capacity(Integer value) {
        if (value != null && value < 0) {
            throw new BaseBadRequestException("Quota must be >= 0");
        }
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
