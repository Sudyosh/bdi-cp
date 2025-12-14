package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.GrantApplicationScoreJpa;
import th.or.bdi.fund.service.votingagenda.dto.GrantApplicationScoreDto.FlatScore;

@Repository
public interface GrantApplicationScoreRepository extends JpaRepository<GrantApplicationScoreJpa, Long> {

        @Query("SELECT g FROM GrantApplicationScoreJpa g WHERE g.grantApplication.id = :grantApplicationId")
        List<GrantApplicationScoreJpa> findByGrantApplicationId(@Param("grantApplicationId") Long grantApplicationId);

        @Query("SELECT g FROM GrantApplicationScoreJpa g WHERE g.grantApplication.id = :grantApplicationId AND g.scoringCriteriaItem.id = :scoringCriteriaItemId")
        Optional<GrantApplicationScoreJpa> findByGrantApplicationIdAndScoringCriteriaItemId(
                        @Param("grantApplicationId") Long grantApplicationId,
                        @Param("scoringCriteriaItemId") Integer scoringCriteriaItemId);

        Optional<GrantApplicationScoreJpa> findByScoringCriteriaItem_IdAndGrantApplication_Id(
                        @Param("scoringCriteriaItemId") Integer scoringCriteriaItemId,
                        @Param("grantApplicationId") Long grantApplicationId);

        @Query(value = """
                        SELECT
                                gas.grant_application_id       AS grantApplicationId,
                                gas.scoring_criteria_item_id   AS scoringCriteriaItemId,
                                gas.score                      AS score
                        FROM fund_grant_application_scores gas
                        JOIN fund_grant_applications ga ON ga.id = gas.grant_application_id
                        WHERE ga.project_id = :projectId
                        ORDER BY gas.grant_application_id, gas.scoring_criteria_item_id
                        """, nativeQuery = true)
        List<FlatScore> listScoresByProject(@Param("projectId") Integer projectId);

        @Query(value = """
                        SELECT
                        gas.grant_application_id AS grantApplicationId,
                        COALESCE(SUM(gas.score), 0) AS totalScore
                        FROM fund_grant_application_scores gas
                        JOIN fund_grant_applications ga ON ga.id = gas.grant_application_id
                        WHERE ga.project_id = :projectId
                        GROUP BY gas.grant_application_id
                        ORDER BY totalScore DESC
                        LIMIT :numberOfCandidates
                        """, nativeQuery = true)
        List<Object[]> findTopNGrantApplicationIdsByTotalScore(@Param("projectId") Integer projectId,
                        @Param("numberOfCandidates") Integer numberOfCandidates);

}
