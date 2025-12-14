package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.ScoringCriteriaItemJpa;

@Repository
public interface ScoringCriteriaItemRepository extends
    JpaRepository<ScoringCriteriaItemJpa, Integer> {
  @Query("""
      SELECT i
      FROM ScoringCriteriaItemJpa i
      WHERE i.votingAgendaItem.project.id = :projectId
        AND i.parent IS NOT NULL
      ORDER BY i.orderOfCriteria ASC
      """)
  List<ScoringCriteriaItemJpa> findSubItemsByProject_Id(@Param("projectId") Integer projectId);

  @Query("""
      SELECT i
      FROM ScoringCriteriaItemJpa i
      WHERE i.votingAgendaItem.project.id = :projectId
        AND i.parent IS NULL
      ORDER BY i.orderOfCriteria ASC
      """)
  List<ScoringCriteriaItemJpa> findParentItemsByProject_Id(@Param("projectId") Integer projectId);

  @Query("""
      SELECT i
      FROM ScoringCriteriaItemJpa i
      WHERE i.votingAgendaItem.id = :agendaId
       AND i.parent IS NOT NULL
      ORDER BY i.orderOfCriteria ASC
      """)
  List<ScoringCriteriaItemJpa> findParentItemsByAgendaId(@Param("agendaId") Long agendaId);

  @Query("""
      SELECT DISTINCT i
      FROM ScoringCriteriaItemJpa i
      LEFT JOIN FETCH i.children
      WHERE i.votingAgendaItem.project.id = :projectId
        AND i.parent IS NULL
      ORDER BY i.orderOfCriteria ASC
      """)
  List<ScoringCriteriaItemJpa> findParentItemsWithChildrenByProject_Id(@Param("projectId") Integer projectId);
}
