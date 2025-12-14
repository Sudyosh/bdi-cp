package th.or.bdi.fund.service.grantapplication.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;

public class WithdrawalDto {

    @Value
    @Builder
    public static class WithdrawalRequest {
        @NotBlank(message = "error.application.withdrawal_reason.required")
        @Size(max = 5000, message = "error.application.withdrawal_reason.max_length")
        private String reason;
    }

    @Value
    @Builder
    public static class WithdrawalResponse {
        private Long id;
        private Long grantApplicationId;
        private String reason;
        private Language status;
        private UserResponse approvedBy;
        private LocalDateTime approvedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
