package th.or.bdi.fund.domain.valueobject;

public class ApplicationStatus {

    public enum Status {
        DRAFT("บันทึกแบบร่าง"),
        PENDING_REVIEW("รอตรวจสอบ"),
        DOCUMENTS_COMPLETED("เอกสารครบถ้วน"),
        RETURNED_FOR_REVISION("ส่งกลับแก้ไข"),
        INCONSISTENT_ATTRIBUTES("คุณสมบัติไม่สอดคล้อง"),
        NOT_FUNDED("ไม่ได้รับทุน"),
        EXPIRED("หมดเวลา"),
        WITHDRAWN("ขอสละสิทธิ์"),
        CONFIRM_WITHDRAWAL("ยืนยันสละสิทธิ์"),
        DELETED("ลบแล้ว");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum SubmitDocumentStatus {
        // flow ส่งเอกสาร
        SUBMIT_DOCUMENT_PENDING_DOCUMENT("รอเอกสาร"),
        SUBMIT_DOCUMENT_PENDING_REVIEW("รอตรวจสอบ"),
        SUBMIT_DOCUMENT_RETURNED_FOR_REVISION("ส่งกลับแก้ไข"),
        SUBMIT_DOCUMENT_WITHDRAWN("ขอสละสิทธิ์"),
        SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL("สละสิทธิ์การพิจารณา"),

        // สำหรับ flow ทำสัญญา
        CONTRACT_WAIR_FOR_SIGNOFF("รอลงนาม"),
        CONTRACT_PENDING_REVIEW("รอตรวจสอบ"),
        CONTRACT_RETURNED_FOR_REVISION("ส่งกลับแก้ไข"),
        CONTRACT_PASSED_REVIEW("ผ่านการตรวจสอบ"),
        CONTRACT_COMPLETED("ทำสัญญาเสร็จสิ้น"),
        CONTRACT_WITHDRAWN("ขอสละสิทธิ์"),
        CONTRACT_CONFIRM_WITHDRAWAL("สละสิทธิ์ทำสัญญา");

        private final String description;

        SubmitDocumentStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        /**
         * คำนวณ SubmitDocumentStatus จาก DocumentStatus ของเอกสารทั้งหมดของผู้ขอทุน
         *
         * Logic การคำนวณ:
         * - รอเอกสาร: ยังไม่ได้อัพโหลดเอกสาร (มี PENDING_DOCUMENT หรือ DRAFT)
         * - รอตรวจสอบ: มีอย่างน้อย 1 เอกสารเป็น "รอตรวจสอบ" (และไม่มีรอเอกสาร)
         * - ส่งกลับแก้ไข: มีอย่างน้อย 1 เอกสารเป็น "ส่งกลับแก้ไข" (และไม่มีรอเอกสาร)
         * - ผ่านการตรวจสอบ: ทุกเอกสารเป็น "เอกสารครบถ้วน"
         *
         * @param documentStatuses List ของ DocumentStatus ของเอกสารทั้งหมด
         * @param currentStatus สถานะปัจจุบันของผู้ขอทุน (เพื่อรักษาสถานะพิเศษ เช่น ขอสละสิทธิ์)
         * @return SubmitDocumentStatus ที่คำนวณได้
         */
        public static SubmitDocumentStatus calculateFromDocumentStatuses(
                java.util.List<DocumentStatus> documentStatuses,
                SubmitDocumentStatus currentStatus) {

            // ถ้าสถานะปัจจุบันเป็นสถานะพิเศษ ให้คงไว้
            if (currentStatus != null) {
                switch (currentStatus) {
                    case SUBMIT_DOCUMENT_WITHDRAWN:
                    case SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL:
                    case CONTRACT_WITHDRAWN:
                    case CONTRACT_CONFIRM_WITHDRAWAL:
                    case CONTRACT_COMPLETED:
                        return currentStatus;
                    default:
                        break;
                }
            }

            if (documentStatuses == null || documentStatuses.isEmpty()) {
                return SUBMIT_DOCUMENT_PENDING_DOCUMENT;
            }

            int totalCount = documentStatuses.size();
            int pendingDocumentCount = 0;  // รอเอกสาร หรือ แบบร่าง
            int pendingReviewCount = 0;    // รอตรวจสอบ
            int returnedForRevisionCount = 0; // ส่งกลับแก้ไข
            int documentsCompletedCount = 0;  // เอกสารครบถ้วน

            for (var status : documentStatuses) {
                if (status == null) {
                    pendingDocumentCount++;
                    continue;
                }

                switch (status) {
                    case DRAFT:
                    case PENDING_DOCUMENT:
                        pendingDocumentCount++;
                        break;
                    case PENDING_REVIEW:
                        pendingReviewCount++;
                        break;
                    case RETURNED_FOR_REVISION:
                    case INCONSISTENT_ATTRIBUTES:
                        returnedForRevisionCount++;
                        break;
                    case DOCUMENTS_COMPLETED:
                        documentsCompletedCount++;
                        break;
                    default:
                        pendingDocumentCount++;
                        break;
                }
            }

            // 1. รอเอกสาร: ยังไม่ได้อัพโหลดเอกสาร
            if (pendingDocumentCount > 0) {
                return SUBMIT_DOCUMENT_PENDING_DOCUMENT;
            }

            // 2. ส่งกลับแก้ไข: มีอย่างน้อย 1 เอกสารเป็น "ส่งกลับแก้ไข"
            if (returnedForRevisionCount > 0) {
                return SUBMIT_DOCUMENT_RETURNED_FOR_REVISION;
            }

            // 3. รอตรวจสอบ: มีอย่างน้อย 1 เอกสารเป็น "รอตรวจสอบ"
            if (pendingReviewCount > 0) {
                return SUBMIT_DOCUMENT_PENDING_REVIEW;
            }

            // 4. ผ่านการตรวจสอบ: ทุกเอกสารเป็น "เอกสารครบถ้วน"
            if (documentsCompletedCount == totalCount) {
                return CONTRACT_PASSED_REVIEW;
            }

            // Default
            return SUBMIT_DOCUMENT_PENDING_DOCUMENT;
        }
    }

    public enum DisbursementStatus {
        PENDING_REVIEW("รอตรวจสอบ"),
        RETURNED_FOR_REVISION("ส่งกลับแก้ไข"),
        PENDING_EX("รอหมายเลข EX"),
        APPROVED("อนุมัติ");

        private final String description;

        DisbursementStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        /**
         * คำนวณ DisbursementStatus จาก DocumentStatus ของเอกสารในงวดเบิกเงิน
         *
         * Logic การคำนวณ:
         * - รอตรวจสอบ: ทุกเอกสารเป็น "รอตรวจสอบ"
         * - ส่งกลับแก้ไข: มีอย่างน้อย 1 เอกสารเป็น "ส่งกลับแก้ไข"
         * - รอหมายเลข EX: ทุกเอกสารเป็น "เอกสารครบถ้วน"
         * - อนุมัติ: เมื่อกรอก EX แล้ว (คงสถานะไว้)
         *
         * @param documentStatuses List ของ DocumentStatus ของเอกสารทั้งหมดในงวด
         * @param currentStatus สถานะปัจจุบัน (เพื่อรักษาสถานะ APPROVED)
         * @param hasExNumber มีหมายเลข EX แล้วหรือไม่
         * @return DisbursementStatus ที่คำนวณได้
         */
        public static DisbursementStatus calculateFromDocumentStatuses(
                java.util.List<DocumentStatus> documentStatuses,
                DisbursementStatus currentStatus,
                boolean hasExNumber) {

            // ถ้ามี EX Number แล้ว ให้เป็น APPROVED
            if (hasExNumber) {
                return APPROVED;
            }

            // ถ้าสถานะปัจจุบันเป็น APPROVED ให้คงไว้
            if (currentStatus == APPROVED) {
                return APPROVED;
            }

            if (documentStatuses == null || documentStatuses.isEmpty()) {
                return PENDING_REVIEW;
            }

            int totalCount = documentStatuses.size();
            int pendingReviewCount = 0;    // รอตรวจสอบ
            int returnedForRevisionCount = 0; // ส่งกลับแก้ไข
            int documentsCompletedCount = 0;  // เอกสารครบถ้วน

            for (var status : documentStatuses) {
                if (status == null) {
                    pendingReviewCount++;
                    continue;
                }

                switch (status) {
                    case PENDING_REVIEW:
                    case DRAFT:
                    case PENDING_DOCUMENT:
                        pendingReviewCount++;
                        break;
                    case RETURNED_FOR_REVISION:
                    case INCONSISTENT_ATTRIBUTES:
                        returnedForRevisionCount++;
                        break;
                    case DOCUMENTS_COMPLETED:
                        documentsCompletedCount++;
                        break;
                    default:
                        pendingReviewCount++;
                        break;
                }
            }

            // 1. ส่งกลับแก้ไข: มีอย่างน้อย 1 เอกสารเป็น "ส่งกลับแก้ไข"
            if (returnedForRevisionCount > 0) {
                return RETURNED_FOR_REVISION;
            }

            // 2. รอหมายเลข EX: ทุกเอกสารเป็น "เอกสารครบถ้วน"
            if (documentsCompletedCount == totalCount && totalCount > 0) {
                return PENDING_EX;
            }

            // 3. รอตรวจสอบ: กรณีอื่นๆ
            return PENDING_REVIEW;
        }
    }

    /**
     * Overall Status ที่รวมสถานะจากทั้ง 3 phase (Application, Submit Document,
     * Disbursement)
     * ใช้สำหรับ dashboard และการนับจำนวนที่ง่ายขึ้น
     */
    public enum OverallStatus {
        // Phase 1: Application Status
        DRAFT("บันทึกแบบร่าง"),
        APPLICATION_PENDING_REVIEW("รอตรวจสอบ"),
        APPLICATION_DOCUMENTS_COMPLETED("เอกสารครบถ้วน"),
        APPLICATION_RETURNED_FOR_REVISION("ส่งกลับแก้ไข"),
        APPLICATION_INCONSISTENT_ATTRIBUTES("คุณสมบัติไม่สอดคล้อง"),
        APPLICATION_NOT_FUNDED("ไม่ได้รับทุน"),
        APPLICATION_EXPIRED("หมดเวลา"),
        APPLICATION_WITHDRAWN("ขอสละสิทธิ์"),
        APPLICATION_CONFIRM_WITHDRAWAL("ยืนยันสละสิทธิ์"),
        APPLICATION_DELETED("ลบแล้ว"),

        // Phase 2: Submit Document Status
        SUBMIT_DOCUMENT_PENDING_DOCUMENT("รอเอกสาร"),
        SUBMIT_DOCUMENT_PENDING_REVIEW("รอตรวจสอบเอกสาร"),
        SUBMIT_DOCUMENT_RETURNED_FOR_REVISION("ส่งกลับแก้ไขเอกสาร"),
        SUBMIT_DOCUMENT_WITHDRAWN("ขอสละสิทธิ์"),
        SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL("สละสิทธิ์การพิจารณา"),

        // Phase 3: Contract Status
        CONTRACT_WAIR_FOR_SIGNOFF("รอลงนาม"),
        CONTRACT_PENDING_REVIEW("รอตรวจสอบสัญญา"),
        CONTRACT_RETURNED_FOR_REVISION("ส่งกลับแก้ไขสัญญา"),
        CONTRACT_PASSED_REVIEW("ผ่านการตรวจสอบสัญญา"),
        CONTRACT_COMPLETED("ทำสัญญาเสร็จสิ้น"),
        CONTRACT_WITHDRAWN("ขอสละสิทธิ์"),
        CONTRACT_CONFIRM_WITHDRAWAL("สละสิทธิ์ทำสัญญา"),

        // Phase 4: Disbursement Status
        DISBURSEMENT_PENDING_REVIEW("รอตรวจสอบการเบิกเงิน"),
        DISBURSEMENT_RETURNED_FOR_REVISION("ส่งกลับแก้ไขการเบิกเงิน"),
        DISBURSEMENT_PENDING_EX("รอหมายเลข EX"),
        DISBURSEMENT_APPROVED("อนุมัติการเบิกเงิน");

        private final String description;

        OverallStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        /**
         * คำนวณ OverallStatus จาก status ทั้ง 3 field
         * Priority: Disbursement > Submit Document > Application
         */
        public static OverallStatus calculate(Status applicationStatus,
                SubmitDocumentStatus submitDocumentStatus,
                DisbursementStatus disbursementStatus) {
            // Phase 3: Disbursement (Priority สูงสุด)
            if (disbursementStatus != null) {
                switch (disbursementStatus) {
                    case PENDING_REVIEW:
                        return OverallStatus.DISBURSEMENT_PENDING_REVIEW;
                    case RETURNED_FOR_REVISION:
                        return OverallStatus.DISBURSEMENT_RETURNED_FOR_REVISION;
                    case PENDING_EX:
                        return OverallStatus.DISBURSEMENT_PENDING_EX;
                    case APPROVED:
                        return OverallStatus.DISBURSEMENT_APPROVED;
                }
            }

            // Phase 2: Submit Document
            if (submitDocumentStatus != null) {
                switch (submitDocumentStatus) {
                    case SUBMIT_DOCUMENT_PENDING_DOCUMENT:
                        return OverallStatus.SUBMIT_DOCUMENT_PENDING_DOCUMENT;
                    case SUBMIT_DOCUMENT_PENDING_REVIEW:
                        return OverallStatus.SUBMIT_DOCUMENT_PENDING_REVIEW;
                    case SUBMIT_DOCUMENT_RETURNED_FOR_REVISION:
                        return OverallStatus.SUBMIT_DOCUMENT_RETURNED_FOR_REVISION;
                    case SUBMIT_DOCUMENT_WITHDRAWN:
                        return OverallStatus.SUBMIT_DOCUMENT_WITHDRAWN;
                    case SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL:
                        return OverallStatus.SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL;

                    case CONTRACT_WAIR_FOR_SIGNOFF:
                        return OverallStatus.CONTRACT_WAIR_FOR_SIGNOFF;
                    case CONTRACT_PENDING_REVIEW:
                        return OverallStatus.CONTRACT_PENDING_REVIEW;
                    case CONTRACT_RETURNED_FOR_REVISION:
                        return OverallStatus.CONTRACT_RETURNED_FOR_REVISION;
                    case CONTRACT_PASSED_REVIEW:
                        return OverallStatus.CONTRACT_PASSED_REVIEW;
                    case CONTRACT_COMPLETED:
                        return OverallStatus.CONTRACT_COMPLETED;
                    case CONTRACT_WITHDRAWN:
                        return OverallStatus.CONTRACT_WITHDRAWN;
                    case CONTRACT_CONFIRM_WITHDRAWAL:
                        return OverallStatus.CONTRACT_CONFIRM_WITHDRAWAL;
                }
            }

            // Phase 1: Application (Priority ต่ำสุด)
            if (applicationStatus != null) {
                switch (applicationStatus) {
                    case DRAFT:
                        return OverallStatus.DRAFT;
                    case PENDING_REVIEW:
                        return OverallStatus.APPLICATION_PENDING_REVIEW;
                    case DOCUMENTS_COMPLETED:
                        return OverallStatus.APPLICATION_DOCUMENTS_COMPLETED;
                    case RETURNED_FOR_REVISION:
                        return OverallStatus.APPLICATION_RETURNED_FOR_REVISION;
                    case INCONSISTENT_ATTRIBUTES:
                        return OverallStatus.APPLICATION_INCONSISTENT_ATTRIBUTES;
                    case CONFIRM_WITHDRAWAL:
                        return OverallStatus.APPLICATION_CONFIRM_WITHDRAWAL;
                    case NOT_FUNDED:
                        return OverallStatus.APPLICATION_NOT_FUNDED;
                    case EXPIRED:
                        return OverallStatus.APPLICATION_EXPIRED;
                    case WITHDRAWN:
                        return OverallStatus.APPLICATION_WITHDRAWN;
                    case DELETED:
                        return OverallStatus.APPLICATION_DELETED;
                }
            }

            // Default
            return OverallStatus.DRAFT;
        }
    }

}
