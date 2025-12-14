package th.or.bdi.fund.domain.valueobject;

import java.time.LocalDateTime;

import th.or.bdi.fund.exception.base.BaseBadRequestException;

public class DateRange {
    private final LocalDateTime start;
    private final LocalDateTime end;

    public DateRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new BaseBadRequestException("Start and end dates are required");
        }
        if (end.isBefore(start)) {
            throw new BaseBadRequestException("End date must be after start date");
        }
        this.start = start;
        this.end = end;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}
