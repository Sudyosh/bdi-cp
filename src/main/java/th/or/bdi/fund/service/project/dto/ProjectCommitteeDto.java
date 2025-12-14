package th.or.bdi.fund.service.project.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.ProjectPermission;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;

public class ProjectCommitteeDto {
    private ProjectCommitteeDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class ProjectCommitteeRequest {
        @NotNull(message = "error.user.id.required")
        Long userId;

        @NotNull(message = "error.committee_type.required")
        String committeeType;

        Set<ProjectPermission> permissions;
    }

    @Value
    @Builder
    public static class ProjectCommitteeResponse {
        Long id;
        UserResponse user;
        String committeeType;
        List<Language> permissions;
        LocalDateTime assignedAt;
    }
}
