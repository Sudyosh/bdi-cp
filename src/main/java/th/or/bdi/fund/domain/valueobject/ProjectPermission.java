package th.or.bdi.fund.domain.valueobject;

public enum ProjectPermission {
    REVIEW_DOCUMENTS("ดูแล แก้ไข ตรวจสอบเอกสาร"),
    SCHEDULE_MEETINGS("นัดหมายพิจารณา"),
    MANAGE_DOCUMENTS("นัดหมายพิจารณา"),
    MANAGE_CONTRACTS("จัดการสัญญา"),
    REQUEST_FUNDS("เบิกเงินสนับสนุน");

    private final String description;

    ProjectPermission(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

}
