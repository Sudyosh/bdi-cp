package th.or.bdi.fund.domain.valueobject;

public enum DocumentStatus {
    DRAFT("แบบร่าง"),
    PENDING_DOCUMENT("รอเอกสาร"),
    PENDING_REVIEW("รอตรวจสอบ"),
    DOCUMENTS_COMPLETED("เอกสารครบถ้วน"),
    RETURNED_FOR_REVISION("ส่งกลับแก้ไข"),
    INCONSISTENT_ATTRIBUTES("คุณสมบัติไม่สอดคล้อง");

    private final String description;

    DocumentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
