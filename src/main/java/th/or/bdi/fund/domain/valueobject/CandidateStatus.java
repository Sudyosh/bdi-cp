package th.or.bdi.fund.domain.valueobject;

/**
 * สถานะของผู้ผ่านคัดเลือก (Selected Candidate Status)
 * ใช้สำหรับหน้ารายชื่อผู้ผ่านคัดเลือก
 */
public enum CandidateStatus {
    // สถานะตามที่แสดงใน CSS spec
    PENDING_REVIEW("รอตรวจสอบ", "#EC920E"),
    PENDING_DOCUMENT("รอเอกสาร", "#A1A1A1"),
    PASSED_REVIEW("ผ่านการตรวจสอบ", "#364B96"),
    RETURNED_FOR_REVISION("ส่งกลับแก้ไข", "#FF4A4B"),
    CONFIRM_WITHDRAWAL("ยืนยันสละสิทธิ์", "#D9D9D9"),
    REQUEST_WITHDRAWAL("ขอสละสิทธิ์", "#000000"),
    CONTRACT_COMPLETED("ทำสัญญาเสร็จสิ้น", "#63BE00");

    private final String description;
    private final String color;

    CandidateStatus(String description, String color) {
        this.description = description;
        this.color = color;
    }

    public String getDescription() {
        return description;
    }

    public String getColor() {
        return color;
    }

    /**
     * แปลงจาก SubmitDocumentStatus เป็น CandidateStatus
     */
    public static CandidateStatus fromSubmitDocumentStatus(ApplicationStatus.SubmitDocumentStatus status) {
        if (status == null) {
            return PENDING_DOCUMENT;
        }
        return switch (status) {
            case SUBMIT_DOCUMENT_PENDING_DOCUMENT -> PENDING_DOCUMENT;
            case SUBMIT_DOCUMENT_PENDING_REVIEW -> PENDING_REVIEW;
            case SUBMIT_DOCUMENT_RETURNED_FOR_REVISION -> RETURNED_FOR_REVISION;
            case SUBMIT_DOCUMENT_WITHDRAWN -> REQUEST_WITHDRAWAL;
            case SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL -> CONFIRM_WITHDRAWAL;
            case CONTRACT_WAIR_FOR_SIGNOFF -> PENDING_REVIEW;
            case CONTRACT_PENDING_REVIEW -> PENDING_REVIEW;
            case CONTRACT_RETURNED_FOR_REVISION -> RETURNED_FOR_REVISION;
            case CONTRACT_PASSED_REVIEW -> PASSED_REVIEW;
            case CONTRACT_COMPLETED -> CONTRACT_COMPLETED;
            case CONTRACT_WITHDRAWN -> REQUEST_WITHDRAWAL;
            case CONTRACT_CONFIRM_WITHDRAWAL -> CONFIRM_WITHDRAWAL;
        };
    }

    /**
     * แปลงจาก ApplicationStatus เป็น CandidateStatus (สำหรับกรณียังไม่มี submitDocumentStatus)
     */
    public static CandidateStatus fromApplicationStatus(ApplicationStatus.Status status) {
        if (status == null) {
            return PENDING_DOCUMENT;
        }
        return switch (status) {
            case DRAFT -> PENDING_DOCUMENT;
            case PENDING_REVIEW -> PENDING_REVIEW;
            case DOCUMENTS_COMPLETED -> PASSED_REVIEW;
            case RETURNED_FOR_REVISION -> RETURNED_FOR_REVISION;
            case INCONSISTENT_ATTRIBUTES -> RETURNED_FOR_REVISION;
            case CONFIRM_WITHDRAWAL -> CONFIRM_WITHDRAWAL;
            case NOT_FUNDED -> CONFIRM_WITHDRAWAL;
            case EXPIRED -> CONFIRM_WITHDRAWAL;
            case WITHDRAWN -> REQUEST_WITHDRAWAL;
            case DELETED -> CONFIRM_WITHDRAWAL;
        };
    }
}
