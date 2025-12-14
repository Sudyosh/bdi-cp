package th.or.bdi.fund.service.selectedcandidate.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.Language;

@SuppressWarnings("ClassCanBeRecord")
public class SelectedCandidateDto {
    private SelectedCandidateDto() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Response DTO สำหรับข้อมูลโครงการทุน (ส่วนบนของหน้า)
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลโครงการทุน")
    public static class ProjectInfoResponse {
        @Schema(description = "รหัสโครงการ (Project ID) สำหรับใช้เรียก API ต่อ", example = "1")
        Integer projectId;

        @Schema(description = "รหัสโครงการทุน", example = "IPP-03-2568")
        String projectCode;

        @Schema(description = "ประเภทโครงการทุน")
        String projectTypeName;

        @Schema(description = "ประเภทผู้รับทุน (เช่น บุคคลธรรมดา, นิติบุคคล)")
        List<String> registrationModes;

        @Schema(description = "ชื่อโครงการทุนเต็ม", example = "โครงการ A")
        String projectFullName;

        @Schema(description = "ชื่อโครงการทุนสั้น", example = "A")
        String projectShortName;

        @Schema(description = "สถานะโครงการ (en: รหัสสถานะ, th: คำอธิบายภาษาไทย)")
        Language status;
    }

    /**
     * Response DTO สำหรับรายชื่อผู้ผ่านคัดเลือก (ตาราง)
     */
    @Value
    @Builder
    @Schema(description = "รายชื่อผู้ผ่านคัดเลือก")
    public static class SelectedCandidateListResponse {
        @Schema(description = "ลำดับ (auto-generated เริ่มที่ 1)", example = "1")
        Long rowNumber;

        @Schema(description = "Application ID สำหรับดูรายละเอียด", example = "1")
        Long applicationId;

        @Schema(description = "รหัสโครงการ (Project ID)", example = "1")
        Integer projectId;

        @Schema(description = "รหัสผู้ใช้ (User ID)", example = "1")
        Long userId;

        @Schema(description = "รหัสบริษัท (Company ID)", example = "1")
        Long companyId;

        @Schema(description = "รหัสโครงการ (Application Code)", example = "IPP-01-2568-001")
        String applicationCode;

        @Schema(description = "ชื่อโครงการ", example = "โครงการ A")
        String projectName;

        @Schema(description = "ชื่อผู้ลงทะเบียน", example = "สมชาย รักชาติ")
        String registrantName;

        @Schema(description = "รูปแบบลงทะเบียน (en: รหัส, th: คำอธิบาย เช่น บุคคลทั่วไป, นิติบุคคล)")
        Language registrationMode;

        @Schema(description = "สถานะ (en: รหัสสถานะ, th: คำอธิบายภาษาไทย)")
        Language status;

        @Schema(description = "สีของสถานะ (Hex color code)", example = "#EC920E")
        String statusColor;

        @Schema(description = "สามารถตรวจสอบได้หรือไม่", example = "true")
        Boolean canReview;

        @Schema(description = "วันที่อัพเดตล่าสุด")
        LocalDateTime updatedAt;
    }

    /**
     * Response DTO สำหรับนับจำนวนตามสถานะ (Tab buttons)
     */
    @Value
    @Builder
    @Schema(description = "จำนวนผู้ผ่านคัดเลือกตามสถานะ")
    public static class CandidateStatusCountResponse {
        @Schema(description = "ชื่อสถานะ (Thai)", example = "รอตรวจสอบ")
        String label;

        @Schema(description = "รหัสสถานะ", example = "PENDING_REVIEW")
        String value;

        @Schema(description = "จำนวน", example = "12")
        long count;

        @Schema(description = "สีของสถานะ (Hex color code)", example = "#EC920E")
        String color;
    }

    /**
     * Request DTO สำหรับค้นหาผู้ผ่านคัดเลือก
     */
    @Value
    @Builder
    @Schema(description = "คำขอค้นหาผู้ผ่านคัดเลือก")
    public static class SelectedCandidateSearchRequest {
        @Schema(description = "คำค้นหา (ชื่อบริษัท หรือ ชื่อผู้ลงทะเบียน)")
        String keyword;

        @Schema(description = "สถานะที่ต้องการกรอง")
        String status;
    }

    /**
     * Response รวมสำหรับหน้ารายชื่อผู้ผ่านคัดเลือก
     */
    @Value
    @Builder
    @Schema(description = "Response รวมสำหรับหน้ารายชื่อผู้ผ่านคัดเลือก")
    public static class SelectedCandidatePageResponse {
        @Schema(description = "ข้อมูลโครงการทุน")
        ProjectInfoResponse projectInfo;

        @Schema(description = "จำนวนตามสถานะ")
        List<CandidateStatusCountResponse> statusCounts;
    }

    // ================== Selection Detail DTOs ==================

    /**
     * Response DTO สำหรับรายละเอียดผู้ผ่านคัดเลือก (หน้า Detail)
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดผู้ผ่านคัดเลือก")
    public static class SelectionDetailResponse {
        @Schema(description = "Application ID", example = "1")
        Long applicationId;

        @Schema(description = "รหัสโครงการ (Project ID)", example = "1")
        Integer projectId;

        @Schema(description = "รหัสผู้ใช้ (User ID)", example = "1")
        Long userId;

        @Schema(description = "รหัสบริษัท (Company ID)", example = "1")
        Long companyId;

        @Schema(description = "รหัสใบสมัคร", example = "IPP-01-2568-001")
        String applicationCode;

        @Schema(description = "ข้อมูลที่ใช้ในการลงทะเบียน")
        RegistrationDataResponse registrationData;

        @Schema(description = "เอกสารที่ต้องแนบในโครงการ")
        List<DocumentReviewResponse> documents;

        @Schema(description = "รายการสัญญา")
        List<ContractListItemResponse> contracts;
    }

    /**
     * Response DTO สำหรับข้อมูลที่ใช้ในการลงทะเบียน
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลที่ใช้ในการลงทะเบียน")
    public static class RegistrationDataResponse {
        @Schema(description = "ประเภทผู้รับทุน (en: รหัส, th: คำอธิบาย)")
        Language granteeType;

        @Schema(description = "ชื่อโครงการภาษาไทย", example = "โครงการพัฒนาเทคโนโลยี AI")
        String projectNameTh;

        @Schema(description = "ชื่อโครงการภาษาอังกฤษ", example = "AI Technology Development Project")
        String projectNameEn;

        @Schema(description = "พื้นที่ดำเนินงาน", example = "กรุงเทพมหานคร")
        String operationArea;

        @Schema(description = "ชื่อย่อโครงการ", example = "AITDP")
        String projectShortName;

        @Schema(description = "เลขทะเบียนผู้เสียภาษี", example = "0105563012345")
        String taxId;

        @Schema(description = "ประเภทธุรกิจ", example = "เทคโนโลยีสารสนเทศ")
        String businessType;

        @Schema(description = "ประเภทธุรกิจย่อย", example = "พัฒนาซอฟต์แวร์")
        String subBusinessType;

        @Schema(description = "Tech Sector (en: รหัส, th: คำอธิบาย)")
        Language techSector;

        @Schema(description = "คำอธิบายภาพรวมโครงการ")
        String projectDescription;
    }

    /**
     * Response DTO สำหรับเอกสารที่ต้องแนบในโครงการ
     */
    @Value
    @Builder
    @Schema(description = "เอกสารที่ต้องแนบในโครงการ")
    public static class DocumentReviewResponse {
        @Schema(description = "รหัสเอกสาร")
        Long documentId;

        @Schema(description = "ลำดับ", example = "1")
        Integer rowNumber;

        @Schema(description = "ชื่อเอกสาร", example = "เอกสารแนบ1")
        String documentName;

        @Schema(description = "วันที่ส่ง", example = "2025-12-03T10:00:00")
        LocalDateTime submittedAt;

        @Schema(description = "สถานะ (en: รหัส, th: คำอธิบาย)")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        @Schema(description = "ชื่อผู้ตรวจจัดการโครงการ", example = "สมชาย รักงาน")
        String projectManagerReviewer;

        @Schema(description = "วันที่ตรวจโดยจัดการโครงการ")
        LocalDateTime projectManagerReviewedAt;

        @Schema(description = "ชื่อผู้ตรวจกฎหมาย", example = "สมหญิง รักกฎหมาย")
        String legalReviewer;

        @Schema(description = "วันที่ตรวจโดยกฎหมาย")
        LocalDateTime legalReviewedAt;

        @Schema(description = "File ID สำหรับดาวน์โหลด")
        Long fileId;

        @Schema(description = "สามารถดำเนินการได้หรือไม่")
        Boolean canAction;
    }

    /**
     * Response DTO สำหรับรายการสัญญา
     */
    @Value
    @Builder
    @Schema(description = "รายการสัญญา")
    public static class ContractListItemResponse {
        @Schema(description = "รหัสสัญญา")
        Long contractId;

        @Schema(description = "ลำดับ", example = "1")
        Integer rowNumber;

        @Schema(description = "ชื่อสัญญา", example = "สัญญาการรับทุน")
        String contractName;

        @Schema(description = "วันที่ส่ง", example = "2025-12-03T10:00:00")
        LocalDateTime submittedAt;

        @Schema(description = "สถานะ (en: รหัส, th: คำอธิบาย)")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        @Schema(description = "ชื่อผู้ตรวจจัดการโครงการ", example = "สมชาย รักงาน")
        String projectManagerReviewer;

        @Schema(description = "วันที่ตรวจโดยจัดการโครงการ")
        LocalDateTime projectManagerReviewedAt;

        @Schema(description = "ชื่อผู้ตรวจกฎหมาย", example = "สมหญิง รักกฎหมาย")
        String legalReviewer;

        @Schema(description = "วันที่ตรวจโดยกฎหมาย")
        LocalDateTime legalReviewedAt;

        @Schema(description = "ชื่อผู้ตรวจผอ.ฝ่าย", example = "สมศรี ผอ.ฝ่าย")
        String directorReviewer;

        @Schema(description = "วันที่ตรวจโดยผอ.ฝ่าย")
        LocalDateTime directorReviewedAt;

        @Schema(description = "File ID สำหรับดาวน์โหลด")
        Long fileId;

        @Schema(description = "สามารถดำเนินการได้หรือไม่")
        Boolean canAction;
    }

    /**
     * Helper: สีของสถานะเอกสาร
     */
    public static String getDocumentStatusColor(DocumentStatus status) {
        if (status == null) {
            return "#A1A1A1";
        }
        return switch (status) {
            case PENDING_REVIEW -> "#EC920E";
            case RETURNED_FOR_REVISION -> "#FF4A4B";
            case DOCUMENTS_COMPLETED -> "#63BE00";
            case PENDING_DOCUMENT -> "#A1A1A1";
            case DRAFT -> "#D9D9D9";
            case INCONSISTENT_ATTRIBUTES -> "#FF4A4B";
        };
    }

    // ================== Approve All Documents DTOs ==================

    /**
     * Request DTO สำหรับผ่านทุกกรณี (Approve All Documents)
     */
    @Value
    @Builder
    @Schema(description = "คำขอผ่านทุกกรณี")
    public static class ApproveAllDocumentsRequest {
        @Schema(description = "เหตุผล", example = "เอกสารครบถ้วนและถูกต้อง", requiredMode = Schema.RequiredMode.REQUIRED)
        String reason;

        @Schema(description = "เลขสัญญา", example = "CONTRACT-2568-001", requiredMode = Schema.RequiredMode.REQUIRED)
        String contractNumber;

        @Schema(description = "วันที่เซ็น", example = "2568-05-20", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate signedDate;

        @Schema(description = "File ID ของไฟล์ข้อมูล", requiredMode = Schema.RequiredMode.REQUIRED)
        Long fileId;
    }

    /**
     * Response DTO สำหรับผ่านทุกกรณี
     */
    @Value
    @Builder
    @Schema(description = "ผลการผ่านทุกกรณี")
    public static class ApproveAllDocumentsResponse {
        @Schema(description = "สำเร็จหรือไม่")
        Boolean success;

        @Schema(description = "ข้อความ")
        String message;

        @Schema(description = "จำนวนเอกสารที่อัพเดท")
        Integer updatedDocumentCount;
    }
}
