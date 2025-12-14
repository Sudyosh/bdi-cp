package th.or.bdi.fund.service.project.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Value;
import th.or.bdi.fund.entity.FileUploadJobJpa;

public final class DisbursementScheduleDto {
    private DisbursementScheduleDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    public static class DisbursementScheduleRequest {
        Long id;

        @NotNull(message = "error.disbursement_schedule.installment_no.required")
        @Min(value = 1, message = "error.disbursement_schedule.installment_no.min")
        Integer installmentNo;

        @NotNull(message = "error.disbursement_schedule.percent.required")
        @DecimalMin(value = "0.0", inclusive = false, message = "error.disbursement_schedule.percent.min")
        BigDecimal percent;

        @NotNull(message = "error.disbursement_schedule.max_amount.required")
        @DecimalMin(value = "0.0", inclusive = true, message = "error.disbursement_schedule.max_amount.min")
        BigDecimal maxAmount;

        @NotNull(message = "error.disbursement_schedule.example_file_id.required")
        Long exampleFileId;

        @NotNull(message = "error.disbursement_schedule.example_file_name.required")
        String exampleFileName;
    }

    @Value
    public static class DisbursementScheduleResponse {
        Long id;
        Integer installmentNo;
        BigDecimal percent;
        BigDecimal maxAmount;
        LocalDate dueDate;
        FileUploadJobJpa exampleFile;
        String exampleFileName;
    }
}
