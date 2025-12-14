package th.or.bdi.fund.service.project.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.Value;
import lombok.experimental.SuperBuilder;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.OrganizationCodeEnum;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleRequest;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleResponse;
import th.or.bdi.fund.service.project.dto.ProjectCommitteeDto.ProjectCommitteeRequest;
import th.or.bdi.fund.service.project.dto.ProjectCommitteeDto.ProjectCommitteeResponse;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldRequest;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldResponse;
import th.or.bdi.fund.service.project.dto.ProjectRegistrationModeDto.ProjectRegistrationModeRequest;
import th.or.bdi.fund.service.project.dto.ProjectRegistrationModeDto.ProjectRegistrationModeResponse;
import th.or.bdi.fund.service.project.dto.ProjectSupportFundDto.ProjectSupportFundRequest;
import th.or.bdi.fund.service.project.dto.ProjectSupportFundDto.ProjectSupportFundResponse;

@SuppressWarnings("ClassCanBeRecord")
public class ProjectDtos {
    private ProjectDtos() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class ProjectTypeResponse {
        Integer id;
        String typeName;
    }

    @Value
    @Builder
    public static class ProjectDocumentRequest {
        Long id; // สำหรับระบุเอกสารที่ต้องการอัปเดต (null = เอกสารใหม่)

        @NotBlank(message = "error.project_document.document_name.required")
        @Size(max = 255, message = "error.project_document.document_name.max")
        String documentName;

        @Size(max = 1000, message = "error.project_document.description.max")
        String description;

        Long fileId; // UploadFileJob id

        @NotNull(message = "error.display_order.required")
        @Min(value = 0, message = "error.display_order.min_zero")
        Integer displayOrder;
    }

    @Data
    @SuperBuilder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectRequest {

        @NotNull(message = "error.project.type.required")
        Integer projectTypeId;

        @NotNull(message = "error.project.organization_code.required")
        OrganizationCodeEnum organizationCode;

        @NotNull(message = "error.project.fiscal_year.required")
        Integer fiscalYear;

        @NotBlank(message = "error.project.fullname.required")
        @Size(max = 255, message = "error.project.fullname.max")
        String projectFullName;

        @NotBlank(message = "error.project.shortname.required")
        @Size(max = 100, message = "error.project.shortname.max")
        String projectShortName;

        @Size(max = 2000, message = "error.project.description.max")
        String description;

        @NotNull(message = "error.start_date.required")
        @FutureOrPresent(message = "error.start_date.future")
        LocalDateTime startDate;

        @NotNull(message = "error.end_date.required")
        LocalDateTime endDate;

        Integer totalQuota;

        @NotNull(message = "error.project.budget.required")
        @DecimalMin(value = "0.0", inclusive = true, message = "budget must be >= 0")
        BigDecimal budget;

        @NotNull(message = "error.project.status.required")
        ProjectStatus.Status status;

        @FutureOrPresent(message = "error.project.scheduled_publish_at.future")
        LocalDateTime scheduledPublishAt;

        Long coverImageFileId;

        // รายละเอียดเอกสารโครงการ
        @Valid
        List<ProjectDocumentRequest> projectDocuments;

        // วันที่แจ้งเตือนล่วงหน้า

        // แจ้งเตือนวันเบิกจ่าย
        @Valid
        @NotNull(message = "error.project.payment_due_notification_schedule.required")
        NotificationScheduleRequest paymentDueNotificationSchedule;

        // แจ้งเตือนวันหมดสัญญา
        @Valid
        @NotNull(message = "error.project.contract_notification_schedule.required")
        NotificationScheduleRequest contractNotificationSchedule;

        // ข้อมูลการสนับสนุนทุน
        @Valid
        @NotNull(message = "error.project_support_fund.required")
        ProjectSupportFundRequest projectSupportFund;

        // เอกสารประกอบการเบิกจ่ายเงินสนับสนุน
        @Valid
        @NotNull(message = "error.project_progress_report.required")
        ProjectDynamicFieldRequest projectProgressReport;

        @Valid
        @NotNull(message = "error.project_closure_approval.required")
        ProjectDynamicFieldRequest projectClosureApproval;

        // หมวดจ่าย
        @Valid
        @NotNull(message = "error.project_map_expense_category.required")
        List<ProjectMapExpenseCategoryRequest> projectMapExpenseCategories;

        // ผู้จัดการโครงการ
        @Valid
        List<ProjectCommitteeRequest> projectManagers;

        // คณะทำงาน
        @Valid
        List<ProjectCommitteeRequest> workingCommittee;

        // คณะอนุกรรมการตรวจสอบ
        @Valid
        List<ProjectCommitteeRequest> reviewCommittee;

        // ผอ. ฝ่าย
        @Valid
        List<ProjectCommitteeRequest> directorOfDepartments;

        // รูปแบบการเข้ารับสมัคร
        @Valid
        List<ProjectRegistrationModeRequest> registrationModes;

        // ข้อมูลนิติบุคคลและบุคคลธรรมดา, เอกสารที่ต้องแนบในโครงการ (dynamic form)
        @Valid
        List<ProjectDynamicFieldRequest> dynamicFields;

    }

    @Data
    @SuperBuilder
    @NoArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class ProjectUpdateRequest extends ProjectRequest {
    }

    @Data
    @SuperBuilder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProjectResponse {
        Integer id;
        ProjectTypeResponse projectType;
        OrganizationCodeEnum organizationCode;
        String projectCode;
        Integer fiscalYear;
        String projectFullName;
        String projectShortName;
        String description;
        LocalDateTime startDate;
        LocalDateTime endDate;
        LocalDateTime scheduledPublishAt;
        Integer totalQuota;
        Language status;
        Language step;
        Language votingAgendaStatus;
        Language notificationResultStatus;
        BigDecimal budget;
        FileUploadJobJpa coverImageFile;
        LocalDateTime createdAt;
        LocalDateTime updatedAt;
        Long participantCount;

        ProjectSupportFundResponse projectSupportFund;
        List<ProjectRegistrationModeResponse> registrationModes;
    }

    @Data
    @SuperBuilder
    @NoArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class ProjectDetailResponse extends ProjectResponse {
        List<ProjectDocumentResponse> projectDocuments;
        NotificationScheduleResponse paymentDueNotificationSchedule;
        NotificationScheduleResponse contractNotificationSchedule;

        List<ProjectMapExpenseCategoryResponse> projectMapExpenseCategories;

        ProjectDynamicFieldResponse projectProgressReport;
        ProjectDynamicFieldResponse projectClosureApproval;

        List<ProjectCommitteeResponse> projectManagers;
        List<ProjectCommitteeResponse> workingCommittee;
        List<ProjectCommitteeResponse> reviewCommittee;
        List<ProjectCommitteeResponse> directorOfDepartments;
        List<ProjectDynamicFieldResponse> dynamicFields;
    }

    @Value
    @Builder
    public static class ProjectDocumentResponse {
        Long id;
        String documentName;
        String description;
        FileUploadJobJpa exampleFile;
        Integer displayOrder;
    }

    @Value
    @Builder
    public static class ProjectSearchRequest {
        String projectName;
        LocalDateTime startDate;
        LocalDateTime endDate;
        String status;
        Integer projectType;
    }

    /**
     * Response DTO สำหรับแสดงรายการสัญญา (Contract List)
     * ดึงข้อมูลจาก ProjectJpa โดยตรง
     */
    @Value
    @Builder
    @Schema(description = "ข้อมูลรายการสัญญา (Contract List)")
    public static class ContractListResponse {
        @Schema(description = "ลำดับ (auto-generated เริ่มที่ 1)", example = "1")
        Long rowNumber;

        @Schema(description = "รหัสโครงการ (Project ID) สำหรับใช้เรียก API ต่อ", example = "1")
        Integer projectId;

        @Schema(description = "รหัสโครงการ", example = "BDI-2568-001")
        String projectCode;

        @Schema(description = "ชื่อโครงการทุน", example = "โครงการสนับสนุนทุนวิจัย")
        String projectFullName;

        @Schema(description = "วันที่อัพเดตล่าสุด", example = "2025-12-03T10:00:00")
        LocalDateTime updatedAt;

        @Schema(description = "สถานะสัญญา (en: รหัสสถานะ, th: คำอธิบายภาษาไทย)")
        Language contractStatus;
    }

    @Value
    public static class ProjectMapExpenseCategoryRequest {
        Long id;

        @NotNull(message = "error.project_map_expense_category.expense_category_id.required")
        Long expenseCategoryId;

        @NotNull(message = "error.project_map_expense_category.support_per_category_percent.required")
        @DecimalMin(value = "0.0", inclusive = false, message = "error.project_map_expense_category.support_per_category_percent.min")
        BigDecimal supportPerCategoryPercent;

        @NotNull(message = "error.project_map_expense_category.max_support_amount.required")
        @DecimalMin(value = "0.0", inclusive = false, message = "error.project_map_expense_category.max_support_amount.min")
        BigDecimal maxSupportAmount;

        @NotNull(message = "error.project_map_expense_category.bdi_support_percent.required")
        @DecimalMin(value = "0.0", inclusive = false, message = "error.project_map_expense_category.bdi_support_percent.min")
        BigDecimal bdiSupportPercent;
    }

    @Value
    public static class ProjectMapExpenseCategoryResponse {
        Long id;
        String name;
        BigDecimal supportPerCategoryPercent;
        BigDecimal maxSupportAmount;
        BigDecimal bdiSupportPercent;
    }

}
