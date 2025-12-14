package th.or.bdi.fund.service.votingagenda.dto;

import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;

@Value
public class VotingAgendaGroupDto {

    @Value
    @Builder
    public static class VotingAgendaProjectSearchRequest {
        String projectName;
        VotingAgendaStatus status;
    }

    @Value
    @Builder
    public static class VotingAgendaParticipantSearchRequest {
        String search;
        ApplicationStatus status;
        String criteria;
    }

}
