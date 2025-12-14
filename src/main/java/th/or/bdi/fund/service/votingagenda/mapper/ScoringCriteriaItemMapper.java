package th.or.bdi.fund.service.votingagenda.mapper;

import th.or.bdi.fund.entity.ScoringCriteriaItemJpa;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.GivenScoreResponse;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaItemResponse;

public class ScoringCriteriaItemMapper {
    private ScoringCriteriaItemMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static ScoringCriteriaItemResponse mapToResponse(ScoringCriteriaItemJpa scoringCriteriaItem) {
        return ScoringCriteriaItemResponse.builder()
                .id(scoringCriteriaItem.getId())
                .parentId(scoringCriteriaItem.getParent() != null ? scoringCriteriaItem.getParent().getId() : null)
                .name(scoringCriteriaItem.getName())
                .orderOfCriteria(scoringCriteriaItem.getOrderOfCriteria())
                .maxScore(scoringCriteriaItem.getMaxScore())
                .createdAt(scoringCriteriaItem.getCreatedAt())
                .updatedAt(scoringCriteriaItem.getUpdatedAt())
                .build();
    }

    public static GivenScoreResponse mapToResponse(ScoringCriteriaItemJpa scoringCriteriaItem, Double givenScore) {
        return GivenScoreResponse.builder()
                .id(scoringCriteriaItem.getId())
                .parentId(scoringCriteriaItem.getParent() != null ? scoringCriteriaItem.getParent().getId() : null)
                .name(scoringCriteriaItem.getName())
                .orderOfCriteria(scoringCriteriaItem.getOrderOfCriteria())
                .maxScore(scoringCriteriaItem.getMaxScore())
                .givenScore(givenScore)
                .createdAt(scoringCriteriaItem.getCreatedAt())
                .updatedAt(scoringCriteriaItem.getUpdatedAt())
                .build();
    }
}
