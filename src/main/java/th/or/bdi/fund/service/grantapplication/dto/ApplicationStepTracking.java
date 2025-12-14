package th.or.bdi.fund.service.grantapplication.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;

public class ApplicationStepTracking {
    private ApplicationStepTracking() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class StepTrackingResponse {
        private Long id;
        private Language step;
        private DocumentStatus status;
        private LocalDateTime submittedAt;
        private LocalDateTime reviewedAt;
        private String reviewerComment;
        private UserResponse reviewedBy;
        private LocalDateTime revisionDueDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Value
    @Builder
    public static class StepReviewRequest {
        private Long stepTrackingId;
        private DocumentStatus status;
        private String comment;
        private LocalDateTime revisionDueDate;
    }
}
