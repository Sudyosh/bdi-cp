package th.or.bdi.fund.service.disbursement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;

@SuppressWarnings("ClassCanBeRecord")
public class DisbursementListDto {

    private DisbursementListDto() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Response สำหรับรายการเบิกเงินสนับสนุน (Disbursement List)
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลรายการเบิกเงินสนับสนุน")
    public static class DisbursementListResponse {
        @Schema(description = "ลำดับ (auto-generated เริ่มที่ 1)", example = "1")
        Long rowNumber;

        @Schema(description = "รหัสโครงการ (Application Code)", example = "IPP-03-2568-003")
        String applicationCode;

        @Schema(description = "ชื่อโครงการ", example = "โครงการ C")
        String projectName;

        @Schema(description = "งวดที่", example = "งวด 2")
        String installment;

        @Schema(description = "หมายเลขงวด", example = "2")
        Integer installmentNumber;

        @Schema(description = "จำนวนเงิน (บาท)", example = "125000.00")
        BigDecimal amount;

        @Schema(description = "วันที่ขอเบิกเงิน", example = "2025-04-14")
        LocalDate requestDate;

        @Schema(description = "สถานะการเบิกเงิน")
        Language status;

        @Schema(description = "สีของสถานะ (hex color)", example = "#EC920E")
        String statusColor;

        @Schema(description = "สามารถตรวจสอบได้หรือไม่", example = "true")
        Boolean canReview;

        @Schema(description = "รหัสใบสมัคร", example = "1")
        Long applicationId;

        @Schema(description = "รหัส Disbursement Plan", example = "1")
        Long disbursementPlanId;

        @Schema(description = "รหัส Installment", example = "1")
        Long installmentId;

        @Schema(description = "วันที่อัพเดตล่าสุด")
        LocalDateTime updatedAt;
    }

    /**
     * Response สำหรับนับจำนวนตามสถานะ
     */
    @Value
    @Builder
    @Schema(description = "จำนวนการเบิกเงินตามสถานะ")
    public static class DisbursementStatusCountResponse {
        @Schema(description = "ชื่อสถานะ (ภาษาไทย)", example = "รอตรวจสอบ")
        String label;

        @Schema(description = "ค่าสถานะ", example = "PENDING_REVIEW")
        String value;

        @Schema(description = "จำนวน", example = "13")
        Long count;

        @Schema(description = "สีของสถานะ (hex color)", example = "#EC920E")
        String color;
    }

    /**
     * Response สำหรับรายละเอียดการตรวจสอบเบิกเงิน
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดการเบิกเงินสำหรับตรวจสอบ")
    public static class DisbursementReviewDetailResponse {
        @Schema(description = "รหัส Disbursement Plan")
        Long disbursementPlanId;

        @Schema(description = "รหัส Installment")
        Long installmentId;

        @Schema(description = "รหัสโครงการ (Application Code)", example = "IPP-03-2568-003")
        String applicationCode;

        @Schema(description = "ชื่อโครงการ", example = "โครงการ C")
        String projectName;

        @Schema(description = "งวดที่", example = "งวด 2")
        String installment;

        @Schema(description = "หมายเลขงวด", example = "2")
        Integer installmentNumber;

        @Schema(description = "จำนวนเงินที่ขอเบิก (บาท)", example = "125000.00")
        BigDecimal requestedAmount;

        @Schema(description = "วันที่ขอเบิกเงิน", example = "2025-04-14")
        LocalDate requestDate;

        @Schema(description = "สถานะปัจจุบัน")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        @Schema(description = "ความคิดเห็นจากผู้ตรวจสอบ")
        String reviewerComment;

        @Schema(description = "วันที่ตรวจสอบ")
        LocalDateTime reviewedAt;

        @Schema(description = "ชื่อผู้ตรวจสอบ")
        String reviewerName;

        @Schema(description = "สามารถดำเนินการได้หรือไม่")
        Boolean canAction;
    }

    /**
     * Request สำหรับตรวจสอบการเบิกเงิน
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลสำหรับตรวจสอบการเบิกเงิน")
    public static class DisbursementReviewRequest {
        @Schema(description = "ผลการตรวจสอบ: APPROVED, RETURNED_FOR_REVISION, PENDING_EX", example = "APPROVED")
        String action;

        @Schema(description = "ความคิดเห็น")
        String comment;

        @Schema(description = "หมายเลข EX (กรณี action = PENDING_EX)")
        String exNumber;
    }

    /**
     * Response สำหรับผลการตรวจสอบ
     */
    @Value
    @Builder
    @Schema(description = "ผลการตรวจสอบการเบิกเงิน")
    public static class DisbursementReviewResponse {
        @Schema(description = "สำเร็จหรือไม่", example = "true")
        Boolean success;

        @Schema(description = "ข้อความ", example = "บันทึกผลการตรวจสอบเรียบร้อย")
        String message;

        @Schema(description = "สถานะใหม่")
        Language newStatus;

        @Schema(description = "สีของสถานะใหม่", example = "#63BE00")
        String newStatusColor;
    }

    // ===================== NEW DTOs for Disbursement Detail Pages =====================

    /**
     * Response สำหรับรายละเอียดการเบิกเงินแบบเต็ม (Full Detail Page)
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดการเบิกเงินแบบเต็ม")
    public static class DisbursementFullDetailResponse {
        // === Header Information ===
        @Schema(description = "รหัสใบสมัคร", example = "1")
        Long applicationId;

        @Schema(description = "รหัส Disbursement Plan", example = "1")
        Long disbursementPlanId;

        @Schema(description = "รหัส Installment", example = "2")
        Long installmentId;

        @Schema(description = "รหัสโครงการ (Application Code)", example = "IPP-03-2568-003")
        String applicationCode;

        @Schema(description = "ชื่อโครงการ", example = "โครงการ C")
        String projectName;

        @Schema(description = "งวดที่", example = "งวด 2")
        String installment;

        @Schema(description = "หมายเลขงวด", example = "2")
        Integer installmentNumber;

        @Schema(description = "จำนวนเงินที่ขอเบิก (บาท)", example = "125000.00")
        BigDecimal requestedAmount;

        @Schema(description = "วันที่ขอเบิกเงิน", example = "2025-04-14")
        LocalDate requestDate;

        @Schema(description = "สถานะปัจจุบัน")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        // === Applicant Information ===
        @Schema(description = "ข้อมูลผู้ยื่นคำขอ")
        ApplicantInfo applicantInfo;

        // === Expense Categories ===
        @Schema(description = "หมวดค่าใช้จ่าย")
        List<ExpenseCategoryDetail> expenseCategories;

        // === Bank Information ===
        @Schema(description = "ข้อมูลบัญชีธนาคาร")
        BankAccountInfo bankAccountInfo;

        // === Documents ===
        @Schema(description = "เอกสารประกอบ")
        List<DocumentInfo> documents;

        // === Review Information ===
        @Schema(description = "ความคิดเห็นจากผู้ตรวจสอบ")
        String reviewerComment;

        @Schema(description = "วันที่ตรวจสอบ")
        LocalDateTime reviewedAt;

        @Schema(description = "ชื่อผู้ตรวจสอบ")
        String reviewerName;

        @Schema(description = "สามารถดำเนินการได้หรือไม่")
        Boolean canAction;

        @Schema(description = "วันที่อัพเดตล่าสุด")
        LocalDateTime updatedAt;
    }

    /**
     * ข้อมูลผู้ยื่นคำขอ
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลผู้ยื่นคำขอ")
    public static class ApplicantInfo {
        @Schema(description = "รหัสผู้ใช้", example = "1")
        Long userId;

        @Schema(description = "ชื่อ-นามสกุล", example = "นายสมชาย ใจดี")
        String displayName;

        @Schema(description = "รหัสบริษัท", example = "1")
        Long companyId;

        @Schema(description = "ชื่อบริษัท (ภาษาไทย)", example = "บริษัท ทดสอบ จำกัด")
        String companyNameTh;

        @Schema(description = "ชื่อบริษัท (ภาษาอังกฤษ)", example = "Test Company Ltd.")
        String companyNameEn;

        @Schema(description = "อีเมล", example = "test@example.com")
        String email;

        @Schema(description = "เบอร์โทรศัพท์", example = "081-234-5678")
        String phoneNumber;
    }

    /**
     * รายละเอียดหมวดค่าใช้จ่าย
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดหมวดค่าใช้จ่าย")
    public static class ExpenseCategoryDetail {
        @Schema(description = "รหัสหมวดค่าใช้จ่าย", example = "1")
        Long expenseCategoryId;

        @Schema(description = "ชื่อหมวดค่าใช้จ่าย", example = "1. ค่าจ้างแรงงานในกระบวนการผลิต")
        String categoryName;

        @Schema(description = "รายการย่อย")
        List<ExpenseSubCategoryDetail> subCategories;

        @Schema(description = "รวมเงินหมวดนี้ (บาท)", example = "50000.00")
        BigDecimal totalAmount;
    }

    /**
     * รายละเอียดหมวดค่าใช้จ่ายย่อย
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดหมวดค่าใช้จ่ายย่อย")
    public static class ExpenseSubCategoryDetail {
        @Schema(description = "รหัสหมวดค่าใช้จ่ายย่อย", example = "1")
        Long subCategoryId;

        @Schema(description = "ชื่อรายการ", example = "ค่าจ้างผู้เชี่ยวชาญ")
        String itemName;

        @Schema(description = "จำนวนเงิน (บาท)", example = "25000.00")
        BigDecimal amount;

        @Schema(description = "หมายเหตุ/รายละเอียด", example = "ค่าจ้างผู้เชี่ยวชาญด้าน IT")
        String remark;
    }

    /**
     * ข้อมูลบัญชีธนาคาร
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลบัญชีธนาคาร")
    public static class BankAccountInfo {
        @Schema(description = "รหัสบัญชีธนาคาร", example = "1")
        Long bankAccountId;

        @Schema(description = "ชื่อธนาคาร", example = "ธนาคารกรุงเทพ")
        String bankName;

        @Schema(description = "สาขา", example = "สาขาสยามพารากอน")
        String branchName;

        @Schema(description = "เลขที่บัญชี", example = "123-4-56789-0")
        String accountNumber;

        @Schema(description = "ชื่อบัญชี", example = "บริษัท ทดสอบ จำกัด")
        String accountName;

        @Schema(description = "ประเภทบัญชี", example = "ออมทรัพย์")
        String accountType;
    }

    /**
     * ข้อมูลเอกสาร
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลเอกสาร")
    public static class DocumentInfo {
        @Schema(description = "รหัสเอกสาร", example = "1")
        Long documentId;

        @Schema(description = "ประเภทเอกสาร", example = "ใบเสร็จรับเงิน")
        String documentType;

        @Schema(description = "ชื่อไฟล์", example = "receipt_001.pdf")
        String fileName;

        @Schema(description = "URL สำหรับดาวน์โหลด", example = "https://storage.example.com/docs/receipt_001.pdf")
        String fileUrl;

        @Schema(description = "ขนาดไฟล์ (bytes)", example = "102400")
        Long fileSize;

        @Schema(description = "สถานะการตรวจสอบเอกสาร")
        Language reviewStatus;

        @Schema(description = "สีของสถานะเอกสาร", example = "#63BE00")
        String reviewStatusColor;

        @Schema(description = "ความคิดเห็นการตรวจสอบ")
        String reviewComment;

        @Schema(description = "สามารถตรวจสอบได้หรือไม่", example = "true")
        Boolean canReview;
    }

    /**
     * Response สำหรับหน้าตรวจสอบการเบิกเงิน (Admin Review Page)
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลสำหรับหน้าตรวจสอบการเบิกเงิน")
    public static class DisbursementReviewPageResponse {
        @Schema(description = "ข้อมูลรายละเอียดการเบิกเงิน")
        DisbursementFullDetailResponse detail;

        @Schema(description = "ประวัติการตรวจสอบ")
        List<ReviewHistoryItem> reviewHistory;

        @Schema(description = "สถานะที่สามารถเลือกได้")
        List<ActionOption> availableActions;
    }

    /**
     * ประวัติการตรวจสอบ
     */
    @Value
    @Builder
    @Schema(description = "ประวัติการตรวจสอบ")
    public static class ReviewHistoryItem {
        @Schema(description = "รหัสประวัติ", example = "1")
        Long historyId;

        @Schema(description = "สถานะ")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#63BE00")
        String statusColor;

        @Schema(description = "ความคิดเห็น")
        String comment;

        @Schema(description = "ชื่อผู้ดำเนินการ", example = "นายทดสอบ ระบบ")
        String actionBy;

        @Schema(description = "วันที่ดำเนินการ")
        LocalDateTime actionAt;
    }

    /**
     * ตัวเลือกการดำเนินการ
     */
    @Value
    @Builder
    @Schema(description = "ตัวเลือกการดำเนินการ")
    public static class ActionOption {
        @Schema(description = "ค่า action", example = "APPROVED")
        String value;

        @Schema(description = "ชื่อแสดง", example = "อนุมัติ")
        String label;

        @Schema(description = "สีของปุ่ม", example = "#63BE00")
        String color;

        @Schema(description = "ต้องใส่ความคิดเห็นหรือไม่", example = "false")
        Boolean requireComment;
    }

    /**
     * Request สำหรับตรวจสอบเอกสารรายชิ้น
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลสำหรับตรวจสอบเอกสาร")
    public static class DocumentReviewRequest {
        @Schema(description = "ผลการตรวจสอบ: APPROVED, REJECTED", example = "APPROVED")
        String action;

        @Schema(description = "ความคิดเห็น")
        String comment;
    }

    /**
     * Response สำหรับผลการตรวจสอบเอกสาร
     */
    @Value
    @Builder
    @Schema(description = "ผลการตรวจสอบเอกสาร")
    public static class DocumentReviewResponse {
        @Schema(description = "สำเร็จหรือไม่", example = "true")
        Boolean success;

        @Schema(description = "ข้อความ", example = "บันทึกผลการตรวจสอบเอกสารเรียบร้อย")
        String message;

        @Schema(description = "รหัสเอกสาร", example = "1")
        Long documentId;

        @Schema(description = "สถานะใหม่")
        Language newStatus;

        @Schema(description = "สีของสถานะใหม่", example = "#63BE00")
        String newStatusColor;
    }

    /**
     * Request สำหรับบันทึกหมายเลข EX
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลสำหรับบันทึกหมายเลข EX")
    public static class ExNumberRequest {
        @Schema(description = "หมายเลข EX", example = "EX-2568-001234")
        String exNumber;

        @Schema(description = "วันที่อนุมัติ", example = "2025-04-20")
        LocalDate approvalDate;

        @Schema(description = "ความคิดเห็น")
        String comment;
    }

    /**
     * Response สำหรับผลการบันทึกหมายเลข EX
     */
    @Value
    @Builder
    @Schema(description = "ผลการบันทึกหมายเลข EX")
    public static class ExNumberResponse {
        @Schema(description = "สำเร็จหรือไม่", example = "true")
        Boolean success;

        @Schema(description = "ข้อความ", example = "บันทึกหมายเลข EX เรียบร้อย")
        String message;

        @Schema(description = "หมายเลข EX", example = "EX-2568-001234")
        String exNumber;

        @Schema(description = "สถานะใหม่")
        Language newStatus;

        @Schema(description = "สีของสถานะใหม่", example = "#63BE00")
        String newStatusColor;
    }

    /**
     * Response สำหรับข้อมูลใบเสร็จ
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลใบเสร็จ")
    public static class ReceiptInfoResponse {
        @Schema(description = "รหัสใบสมัคร", example = "1")
        Long applicationId;

        @Schema(description = "รหัส Installment", example = "2")
        Long installmentId;

        @Schema(description = "รหัสโครงการ", example = "IPP-03-2568-003")
        String applicationCode;

        @Schema(description = "ชื่อโครงการ", example = "โครงการ C")
        String projectName;

        @Schema(description = "งวดที่", example = "งวด 2")
        String installment;

        @Schema(description = "หมายเลขงวด", example = "2")
        Integer installmentNumber;

        @Schema(description = "จำนวนเงินที่อนุมัติ (บาท)", example = "125000.00")
        BigDecimal approvedAmount;

        @Schema(description = "หมายเลข EX", example = "EX-2568-001234")
        String exNumber;

        @Schema(description = "วันที่อนุมัติ", example = "2025-04-20")
        LocalDate approvalDate;

        @Schema(description = "ข้อมูลบัญชีธนาคาร")
        BankAccountInfo bankAccountInfo;

        @Schema(description = "สถานะ")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#63BE00")
        String statusColor;

        @Schema(description = "URL สำหรับดาวน์โหลดใบเสร็จ")
        String receiptUrl;
    }

}
