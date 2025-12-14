package th.or.bdi.fund.domain.valueobject;

public class ProjectStatus {
    public enum Status {
        DRAFT("แบบร่าง"),
        WAITING_FOR_REGISTRATION("รอเปิดลงทะเบียน"),
        OPEN("เปิดลงทะเบียน"),
        CLOSED("สิ้นสุดลงทะเบียน"),
        FULL("ผู้เข้าร่วมเต็ม"),
        ENDED("สิ้นสุดโครงการ"),
        DELETED("ลบแล้ว");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum VotingAgendaStatus {
        WAITING_FOR_APPOINTMENT("รอนัดหมาย"),
        APPOINTMENT_COMPLETED("นัดหมายแล้ว"),
        PENDING_VOTING("รอลงคะแนน"),
        WAITING_FOR_MEETING("รอการประชุม"), // APPOINTMENT_COMPLETED + PENDING_VOTING
        PENDING_CERTIFICATION("รอรับรอง"),
        CERTIFICATION_COMPLETED("รับรองเสร็จสิ้น"),
        NOT_CERTIFIED("ไม่รับรอง"),
        CANCELLED("ยกเลิก");

        private final String description;

        VotingAgendaStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum NotificationResultStatus {

        WAIT_FOR_ESARABUN("รอเลข E-สารบัญ"),
        WAIT_FOR_SIGNOFF("รอลงนาม"),
        SIGNOFF_COMPLETED("ลงนามเสร็จสิ้น"),
        CANCELLED("ยกเลิก");

        private final String description;

        NotificationResultStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum ContractStatus {
        PROCESSING("กำลังดำเนินการ"),
        PENDING_REVIEW("รอตรวจสอบ"),
        PENDING_SIGNOFF("รอลงนาม"),
        COMPLETED("ทำสัญญาเสร็จสิ้น"),
        CANCELLED("ยกเลิก");

        private final String description;

        ContractStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        /**
         * คำนวณ ContractStatus จาก SubmitDocumentStatus ของผู้ขอทุนทั้งหมดในโครงการ
         *
         * Logic การคำนวณ:
         * - PROCESSING: มีอย่างน้อย 1 คนเป็น รอเอกสาร
         * - PENDING_REVIEW: มีอย่างน้อย 1 คนเป็น รอตรวจสอบ หรือ ส่งกลับแก้ไข (และไม่มีรอเอกสาร)
         * - PENDING_SIGNOFF: ทุกคนเป็น ผ่านการตรวจสอบ หรือ ยืนยันสละสิทธิ์ หรือ ขอสละสิทธิ์
         * - COMPLETED: ทุกคนเป็น ทำสัญญาเสร็จสิ้น หรือ ยืนยันสละสิทธิ์ หรือ ขอสละสิทธิ์
         *
         * @param submitDocumentStatuses List ของ SubmitDocumentStatus ของผู้ขอทุนทั้งหมด
         * @return ContractStatus ที่คำนวณได้
         */
        public static ContractStatus calculateFromSubmitDocumentStatuses(
                java.util.List<th.or.bdi.fund.domain.valueobject.ApplicationStatus.SubmitDocumentStatus> submitDocumentStatuses) {

            if (submitDocumentStatuses == null || submitDocumentStatuses.isEmpty()) {
                return PROCESSING;
            }

            int totalCount = submitDocumentStatuses.size();
            int pendingDocumentCount = 0;    // รอเอกสาร
            int pendingReviewCount = 0;      // รอตรวจสอบ
            int returnedForRevisionCount = 0; // ส่งกลับแก้ไข
            int passedReviewCount = 0;       // ผ่านการตรวจสอบ (รอลงนาม)
            int completedCount = 0;          // ทำสัญญาเสร็จสิ้น
            int withdrawnCount = 0;          // ขอสละสิทธิ์
            int confirmWithdrawalCount = 0;  // ยืนยันสละสิทธิ์

            for (var status : submitDocumentStatuses) {
                if (status == null) {
                    pendingDocumentCount++;
                    continue;
                }

                switch (status) {
                    // รอเอกสาร
                    case SUBMIT_DOCUMENT_PENDING_DOCUMENT:
                        pendingDocumentCount++;
                        break;

                    // รอตรวจสอบ
                    case SUBMIT_DOCUMENT_PENDING_REVIEW:
                    case CONTRACT_PENDING_REVIEW:
                        pendingReviewCount++;
                        break;

                    // ส่งกลับแก้ไข
                    case SUBMIT_DOCUMENT_RETURNED_FOR_REVISION:
                    case CONTRACT_RETURNED_FOR_REVISION:
                        returnedForRevisionCount++;
                        break;

                    // ผ่านการตรวจสอบ (รอลงนาม)
                    case CONTRACT_PASSED_REVIEW:
                    case CONTRACT_WAIR_FOR_SIGNOFF:
                        passedReviewCount++;
                        break;

                    // ทำสัญญาเสร็จสิ้น
                    case CONTRACT_COMPLETED:
                        completedCount++;
                        break;

                    // ขอสละสิทธิ์
                    case SUBMIT_DOCUMENT_WITHDRAWN:
                    case CONTRACT_WITHDRAWN:
                        withdrawnCount++;
                        break;

                    // ยืนยันสละสิทธิ์
                    case SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL:
                    case CONTRACT_CONFIRM_WITHDRAWAL:
                        confirmWithdrawalCount++;
                        break;

                    default:
                        pendingDocumentCount++;
                        break;
                }
            }

            // 1. PROCESSING: มีอย่างน้อย 1 คนเป็น รอเอกสาร
            if (pendingDocumentCount > 0) {
                return PROCESSING;
            }

            // 2. PENDING_REVIEW: มีอย่างน้อย 1 คนเป็น รอตรวจสอบ หรือ ส่งกลับแก้ไข (และไม่มีรอเอกสาร)
            if (pendingReviewCount > 0 || returnedForRevisionCount > 0) {
                return PENDING_REVIEW;
            }

            // 3. PENDING_SIGNOFF: ทุกคนเป็น ผ่านการตรวจสอบ หรือ ยืนยันสละสิทธิ์ หรือ ขอสละสิทธิ์
            if ((passedReviewCount + confirmWithdrawalCount + withdrawnCount) == totalCount && passedReviewCount > 0) {
                return PENDING_SIGNOFF;
            }

            // 4. COMPLETED: ทุกคนเป็น ทำสัญญาเสร็จสิ้น หรือ ยืนยันสละสิทธิ์ หรือ ขอสละสิทธิ์
            if ((completedCount + confirmWithdrawalCount + withdrawnCount) == totalCount && completedCount > 0) {
                return COMPLETED;
            }

            // Default: PROCESSING
            return PROCESSING;
        }
    }

}
