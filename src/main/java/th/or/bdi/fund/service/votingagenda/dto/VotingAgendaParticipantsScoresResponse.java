package th.or.bdi.fund.service.votingagenda.dto;

import java.util.Map;

import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;

@Value
@Builder
public class VotingAgendaParticipantsScoresResponse {
    GrantApplicationResponse grantApplication;
    String code;
    Language status;
    Map<String, Double> scores; // key: orderOfCriteria (e.g., "1.1"), value: score
    double totalScore;
}
