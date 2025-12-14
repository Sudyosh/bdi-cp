package th.or.bdi.fund.service.selectedcandidate.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;

@SuppressWarnings("ClassCanBeRecord")
public class ReviewDto {
    private ReviewDto() {
        throw new IllegalStateException("Utility class");
    }

    // ================== Response DTOs ==================

    /**
     * Response รวมสำหรับหน้าตรวจสอบ
     */
    @Value
    @Builder
    @Schema(description = "Response รวมสำหรับหน้าตรวจสอบ")
    public static class ReviewPageResponse {
        @Schema(description = "งวดงานและแผนรายการเบิกเงินสนับสนุน")
        List<InstallmentResponse> installments;

        @Schema(description = "รายการเอกสาร")
        List<DocumentItemResponse> documents;

        @Schema(description = "สถานะแผนการเงินรวม")
        Language financialPlanStatus;

        @Schema(description = "สีของสถานะแผนการเงินรวม")
        String financialPlanStatusColor;
    }

    /**
     * Response DTO สำหรับงวดงาน
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลงวดงาน")
    public static class InstallmentResponse {
        @Schema(description = "รหัสงวด")
        Long installmentId;

        @Schema(description = "ลำดับงวด", example = "1")
        Integer installmentNumber;

        @Schema(description = "เปอร์เซ็นต์ของงวด", example = "25")
        BigDecimal percentage;

        @Schema(description = "วันที่ส่งมอบ", example = "2568-06-15")
        LocalDate deliverDate;

        @Schema(description = "สนับสนุนสูงสุดของงวด", example = "125000.00")
        BigDecimal maxSupportAmount;

        @Schema(description = "รายการหมวดค่าใช้จ่ายในงวด")
        List<ExpenseCategoryItemResponse> categories;
    }

    /**
     * Response DTO สำหรับหมวดค่าใช้จ่ายในงวด
     */
    @Value
    @Builder
    @Schema(description = "รายการหมวดค่าใช้จ่าย")
    public static class ExpenseCategoryItemResponse {
        @Schema(description = "รหัสหมวด")
        Long categoryId;

        @Schema(description = "หมวด", example = "1")
        Integer categoryNumber;

        @Schema(description = "รายการหมวดย่อย")
        List<SubCategoryItemResponse> subCategories;
    }

    /**
     * Response DTO สำหรับหมวดย่อย
     */
    @Value
    @Builder
    @Schema(description = "รายการหมวดย่อย")
    public static class SubCategoryItemResponse {
        @Schema(description = "รหัสหมวดย่อย")
        Long subCategoryId;

        @Schema(description = "หมวดย่อย", example = "1.1")
        String subCategoryCode;

        @Schema(description = "ชื่อหมวด", example = "การพัฒนาต้นแบบ")
        String categoryName;

        @Schema(description = "สนับสนุนต่อหมวด (%)", example = "25")
        BigDecimal supportPerCategoryPercent;

        @Schema(description = "สนับสนุนสูงสุด (บาท)", example = "125000.00")
        BigDecimal maxSupportAmount;

        @Schema(description = "BDI สนับสนุน (%)", example = "50")
        BigDecimal bdiSupportPercent;

        @Schema(description = "ขอเงินสนับสนุน (บาท)", example = "75000.00")
        BigDecimal requestedAmount;

        @Schema(description = "ขอเงินสนับสนุนรวม (บาท)", example = "125000.00")
        BigDecimal totalRequestedAmount;
    }

    /**
     * Response DTO สำหรับรายการเอกสาร (sidebar)
     */
    @Value
    @Builder
    @Schema(description = "รายการเอกสาร")
    public static class DocumentItemResponse {
        @Schema(description = "รหัสเอกสาร")
        Long documentId;

        @Schema(description = "ชื่อเอกสาร", example = "แผนการเงิน")
        String documentName;

        @Schema(description = "สถานะ (en: รหัส, th: คำอธิบาย)")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        @Schema(description = "เป็นเอกสารที่กำลังเลือกอยู่หรือไม่")
        Boolean isSelected;

        @Schema(description = "ประเภทเอกสาร (FINANCIAL_PLAN, DOCUMENT_1, DOCUMENT_2, ...)")
        String documentType;
    }

    /**
     * Response DTO สำหรับรายละเอียดเอกสาร (เมื่อเลือกเอกสารใด document)
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดเอกสาร")
    public static class DocumentDetailResponse {
        @Schema(description = "รหัสเอกสาร")
        Long documentId;

        @Schema(description = "ชื่อเอกสาร", example = "เอกสารที่ 1")
        String documentName;

        @Schema(description = "สถานะ (en: รหัส, th: คำอธิบาย)")
        Language status;

        @Schema(description = "สีของสถานะ")
        String statusColor;

        @Schema(description = "File ID สำหรับดาวน์โหลด/preview")
        Long fileId;

        @Schema(description = "File URL สำหรับ preview")
        String fileUrl;
    }

    // ================== Request DTOs ==================

    /**
     * Request DTO สำหรับพิจารณาเอกสาร
     */
    @Value
    @Builder
    @Schema(description = "คำขอพิจารณาเอกสาร")
    public static class ReviewDocumentRequest {
        @Schema(description = "ผลการพิจารณา: APPROVED (ผ่านพิจารณา), RETURNED_FOR_REVISION (แก้ไขเอกสาร)",
                example = "APPROVED", required = true)
        String decision;

        @Schema(description = "หมายเหตุ (ถ้ามี)")
        String comment;

        @Schema(description = "ระยะเวลาที่สามารถแก้ไขได้ (กรณีส่งกลับแก้ไข)", example = "2568-05-20")
        LocalDate revisionDueDate;
    }

    /**
     * Response DTO สำหรับผลการพิจารณาเอกสาร
     */
    @Value
    @Builder
    @Schema(description = "ผลการพิจารณาเอกสาร")
    public static class ReviewDocumentResponse {
        @Schema(description = "สำเร็จหรือไม่")
        Boolean success;

        @Schema(description = "ข้อความ")
        String message;

        @Schema(description = "สถานะใหม่")
        Language newStatus;

        @Schema(description = "สีของสถานะใหม่")
        String newStatusColor;
    }

    // ================== Helper Methods ==================

    /**
     * สีของสถานะเอกสาร
     */
    public static String getStatusColor(String statusCode) {
        if (statusCode == null) {
            return "#A1A1A1";
        }
        return switch (statusCode) {
            case "PENDING_REVIEW" -> "#EC920E";
            case "RETURNED_FOR_REVISION" -> "#FF4A4B";
            case "DOCUMENTS_COMPLETED" -> "#63BE00";
            case "PENDING_DOCUMENT" -> "#A1A1A1";
            case "DRAFT" -> "#D9D9D9";
            case "INCONSISTENT_ATTRIBUTES" -> "#FF4A4B";
            default -> "#A1A1A1";
        };
    }
}
