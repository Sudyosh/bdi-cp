package th.or.bdi.fund.domain.valueobject;

public enum WithdrawalStatus {
    PENDING_REVIEW("รอตรวจสอบ"),
    CONFIRM_WITHDRAWAL("ยืนยันสละสิทธิ์"),
    WITHDRAWN("ขอสละสิทธิ์"),
    CANCELLED("ยกเลิกการสละสิทธิ์");

    private final String description;

    WithdrawalStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canAction() {
        return this == PENDING_REVIEW;
    }
}
