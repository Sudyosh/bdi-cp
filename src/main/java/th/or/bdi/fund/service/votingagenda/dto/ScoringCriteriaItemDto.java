
package th.or.bdi.fund.service.votingagenda.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.SuperBuilder;

public class ScoringCriteriaItemDto {

    @Value
    @Builder
    public static class ScoringCriteriaParentRequest {
        String name;
        List<ScoringCriteriaItemRequest> scoringCriteriaItems;
    }

    @Value
    @Builder
    public static class ScoringCriteriaParentUpdateRequest {
        Integer id;
        String name;
        List<ScoringCriteriaItemUpdateRequest> scoringCriteriaItems;
    }

    @SuperBuilder
    @Getter
    @Setter
    public static class ScoringCriteriaItemResponse {
        Integer id;
        Integer parentId;
        String name;
        String orderOfCriteria;
        Double maxScore;

        LocalDateTime createdAt;
        LocalDateTime updatedAt;
    }

    @Getter
    @Setter
    @SuperBuilder
    @EqualsAndHashCode(callSuper = true)
    public static class GivenScoreResponse extends ScoringCriteriaItemResponse {
        Double givenScore;
    }

    @Value
    @Builder
    public static class ScoringCriteriaItemRequest {
        String name;
        Double maxScore;
    }

    @Value
    @Builder
    public static class ScoringCriteriaItemUpdateRequest {
        Integer id;
        String name;
        Double maxScore;
    }
}