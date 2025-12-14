package th.or.bdi.fund.service.project.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

public class ProjectRegistrationModeDto {

    private ProjectRegistrationModeDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class ProjectRegistrationModeRequest {
        @NotNull(message = "error.registration_mode.id.required")
        Long modeId;
    }

    @Value
    @Builder
    public static class ProjectRegistrationModeResponse {
        Long id;
        String modeNameEN;
        String modeNameTH;
    }
}
