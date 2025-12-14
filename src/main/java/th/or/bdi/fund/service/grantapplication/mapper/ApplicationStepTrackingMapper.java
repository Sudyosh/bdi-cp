package th.or.bdi.fund.service.grantapplication.mapper;

import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.ApplicationStepTrackingJpa;
import th.or.bdi.fund.service.admin.mapper.UserMapper;
import th.or.bdi.fund.service.grantapplication.dto.ApplicationStepTracking.StepTrackingResponse;

public class ApplicationStepTrackingMapper {
    private ApplicationStepTrackingMapper() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Map ApplicationStepTrackingJpa เป็น StepTrackingResponse
     */
    public static StepTrackingResponse mapToStepTrackingResponse(ApplicationStepTrackingJpa stepTracking) {
        return StepTrackingResponse.builder()
                .id(stepTracking.getId())
                .step(new Language(stepTracking.getStep().name(), stepTracking.getStep().getDescription()))
                .status(stepTracking.getStatus())
                .submittedAt(stepTracking.getSubmittedAt())
                .reviewedAt(stepTracking.getReviewedAt())
                .reviewerComment(stepTracking.getReviewerComment())
                .reviewedBy(UserMapper.toResponse(stepTracking.getReviewedBy()))
                .revisionDueDate(stepTracking.getRevisionDueDate())
                .createdAt(stepTracking.getCreatedAt())
                .updatedAt(stepTracking.getUpdatedAt())
                .build();
    }
}
