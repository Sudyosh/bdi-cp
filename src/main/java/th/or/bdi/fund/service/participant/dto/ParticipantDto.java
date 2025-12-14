package th.or.bdi.fund.service.participant.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;

public class ParticipantDto {
    private ParticipantDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class ParticipantSearchRequest {
        private ApplicationStatus.Status status;
        private String search;
    }

    @Value
    @Builder
    public static class ParticipantResponse {
        private Long grantApplicationId;
        private String applicationCode;
        private Language projectName;
        private UserResponse participant;
        private String registrationMode;
        private ApplicationStatus.Status applicationStatus;
        private LocalDateTime registeredAt;
        private LocalDateTime submittedAt;
        private LocalDateTime updatedAt;
    }

}
