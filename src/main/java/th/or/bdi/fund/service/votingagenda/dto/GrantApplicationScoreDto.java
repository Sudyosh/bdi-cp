package th.or.bdi.fund.service.votingagenda.dto;

public class GrantApplicationScoreDto {
    public static interface FlatScore {
        Long getGrantApplicationId();

        Integer getScoringCriteriaItemId();

        Double getScore();
    }
}
