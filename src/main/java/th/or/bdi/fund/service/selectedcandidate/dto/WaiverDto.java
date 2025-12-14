package th.or.bdi.fund.service.selectedcandidate.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.WithdrawalStatus;

@SuppressWarnings("ClassCanBeRecord")
public class WaiverDto {
    private WaiverDto() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Response DTO สำหรับรายการขอสละสิทธิ์ (ตาราง)
     */
    @Value
    @Builder
    @Schema(description = "รายการขอสละสิทธิ์")
    public static class WaiverListResponse {
        @Schema(description = "รหัสขอสละสิทธิ์")
        Long waiverId;

        @Schema(description = "ลำดับ", example = "1")
        Integer rowNumber;

        @Schema(description = "ชื่อเอกสาร", example = "ขอสละสิทธิ์")
        String documentName;

        @Schema(description = "วันที่ส่ง", example = "2025-12-03T10:00:00")
        LocalDateTime submittedAt;

        @Schema(description = "สถานะ (en: รหัส, th: คำอธิบาย)")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        @Schema(description = "ชื่อผู้ตรวจ", example = "สมชาย รักงาน")
        String reviewerName;

        @Schema(description = "วันที่ตรวจ")
        LocalDateTime reviewedAt;

        @Schema(description = "สามารถดำเนินการได้หรือไม่")
        Boolean canAction;
    }

    /**
     * Response DTO สำหรับรายละเอียดขอสละสิทธิ์ (Modal)
     */
    @Value
    @Builder
    @Schema(description = "รายละเอียดขอสละสิทธิ์")
    public static class WaiverDetailResponse {
        @Schema(description = "รหัสขอสละสิทธิ์")
        Long waiverId;

        @Schema(description = "ชื่อเอกสาร", example = "ขอสละสิทธิ์")
        String documentName;

        @Schema(description = "สถานะ (en: รหัส, th: คำอธิบาย)")
        Language status;

        @Schema(description = "สีของสถานะ", example = "#EC920E")
        String statusColor;

        @Schema(description = "ยืนยันการสละสิทธิ์", example = "true")
        Boolean confirmWithdrawal;

        @Schema(description = "คำอธิบายการขอสละสิทธิ์", example = "ไม่สามารถดำเนินโครงการต่อได้")
        String reason;

        @Schema(description = "วันที่ส่งขอสละสิทธิ์")
        LocalDateTime submittedAt;

        @Schema(description = "ชื่อผู้ตรวจ", example = "สมชาย รักงาน")
        String reviewerName;

        @Schema(description = "วันที่ตรวจ")
        LocalDateTime reviewedAt;

        @Schema(description = "สามารถดำเนินการได้หรือไม่")
        Boolean canAction;
    }

    /**
     * Request DTO สำหรับตรวจสอบการขอสละสิทธิ์
     */
    @Value
    @Builder
    @Schema(description = "คำขอตรวจสอบการสละสิทธิ์")
    public static class WaiverReviewRequest {
        @Schema(description = "การตัดสินใจ (APPROVED = ยอมรับ, REJECTED = ปฏิเสธ)", example = "APPROVED", requiredMode = Schema.RequiredMode.REQUIRED)
        String decision;

        @Schema(description = "ความคิดเห็น", example = "อนุมัติการสละสิทธิ์")
        String comment;
    }

    /**
     * Response DTO สำหรับผลการตรวจสอบการขอสละสิทธิ์
     */
    @Value
    @Builder
    @Schema(description = "ผลการตรวจสอบการสละสิทธิ์")
    public static class WaiverReviewResponse {
        @Schema(description = "สำเร็จหรือไม่")
        Boolean success;

        @Schema(description = "ข้อความ")
        String message;

        @Schema(description = "สถานะใหม่ (en: รหัส, th: คำอธิบาย)")
        Language newStatus;

        @Schema(description = "สีของสถานะใหม่")
        String newStatusColor;
    }

    /**
     * Helper: สีของสถานะสละสิทธิ์
     */
    public static String getWithdrawalStatusColor(WithdrawalStatus status) {
        if (status == null) {
            return "#A1A1A1";
        }
        return switch (status) {
            case PENDING_REVIEW -> "#EC920E";
            case CONFIRM_WITHDRAWAL -> "#63BE00";
            case WITHDRAWN -> "#364B96";
            case CANCELLED -> "#A1A1A1";
        };
    }
}
