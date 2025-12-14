package th.or.bdi.fund.domain.valueobject;

public enum CertifyStatus {
    PENDING_CERTIFICATION("รอรับรอง"),
    CERTIFICATION_COMPLETED("รับรองเสร็จสิ้น");

    private final String description;

    CertifyStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
