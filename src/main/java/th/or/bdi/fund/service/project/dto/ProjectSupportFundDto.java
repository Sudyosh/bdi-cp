package th.or.bdi.fund.service.project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Value;
import th.or.bdi.fund.service.project.dto.DisbursementScheduleDto.DisbursementScheduleRequest;
import th.or.bdi.fund.service.project.dto.DisbursementScheduleDto.DisbursementScheduleResponse;

public final class ProjectSupportFundDto {
    private ProjectSupportFundDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    public static class ProjectSupportFundRequest {
        @NotNull(message = "error.project_support_fund.total_support_amount.required")
        @DecimalMin(value = "0.0", inclusive = true, message = "error.project_support_fund.total_support_amount.min")
        BigDecimal totalSupportAmount;

        @NotNull(message = "error.project_support_fund.max_approved_projects.required")
        @Min(value = 0, message = "error.project_support_fund.max_approved_projects.min")
        Integer maxApprovedProjects;

        @NotNull(message = "error.project_support_fund.max_support_per_project.required")
        @DecimalMin(value = "0.0", inclusive = true, message = "error.project_support_fund.max_support_per_project.min")
        BigDecimal maxSupportPerProject;

        @Valid
        List<DisbursementScheduleRequest> disbursementSchedules;
    }

    @Value
    public static class ProjectSupportFundResponse {
        Long id;
        BigDecimal totalSupportAmount;
        Integer maxApprovedProjects;
        BigDecimal maxSupportPerProject;
        LocalDateTime createdAt;
        LocalDateTime updatedAt;
        List<DisbursementScheduleResponse> disbursementSchedules;
    }
}
