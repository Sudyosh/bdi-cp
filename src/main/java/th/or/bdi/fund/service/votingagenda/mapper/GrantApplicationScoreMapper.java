package th.or.bdi.fund.service.votingagenda.mapper;

import java.util.Map;

import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.service.grantapplication.mapper.GrantApplicationMapper;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaParticipantsScoresResponse;

public class GrantApplicationScoreMapper {
    private GrantApplicationScoreMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static VotingAgendaParticipantsScoresResponse mapToVotingAgendaParticipantsScoresResponse(
            GrantApplicationJpa grantApplication,
            Map<String, Double> scoresMap, double totalScore, Language projectGrantName) {

        Language status = new Language(grantApplication.getApplicationStatus().name(),
                grantApplication.getApplicationStatus().getDescription());

        return VotingAgendaParticipantsScoresResponse.builder()
                .grantApplication(GrantApplicationMapper.mapToResponse(grantApplication, projectGrantName))
                .code(grantApplication.getApplicationCode())
                .status(status)
                .scores(scoresMap)
                .totalScore(totalScore)
                .build();
    }
}
