package th.or.bdi.fund.service.participant.mapper;

import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.service.admin.mapper.UserMapper;
import th.or.bdi.fund.service.participant.dto.ParticipantDto.ParticipantResponse;

public class ParticipantMapper {
    private ParticipantMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static ParticipantResponse mapToResponse(GrantApplicationJpa grantApplication) {
        return ParticipantResponse.builder()
                .grantApplicationId(grantApplication.getId())
                .applicationCode(grantApplication.getApplicationCode())
                .projectName(new Language(grantApplication.getProject().getProjectFullName(),
                        grantApplication.getProject().getProjectShortName()))
                .participant(UserMapper.toResponse(grantApplication.getUser()))
                .registrationMode(grantApplication.getRegistrationMode())
                .applicationStatus(grantApplication.getApplicationStatus())
                .registeredAt(grantApplication.getRegisteredAt())
                .submittedAt(grantApplication.getSubmittedAt())
                .updatedAt(grantApplication.getUpdatedAt())
                .build();
    }
}
