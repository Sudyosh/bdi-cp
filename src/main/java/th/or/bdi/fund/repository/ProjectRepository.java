package th.or.bdi.fund.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStep;
import th.or.bdi.fund.entity.ProjectJpa;

@Repository
public interface ProjectRepository extends JpaRepository<ProjectJpa, Integer>, JpaSpecificationExecutor<ProjectJpa> {

  @Query("SELECT p FROM ProjectJpa p WHERE " +
      "(:projectName IS NULL OR " +
      "LOWER(p.projectFullName) LIKE LOWER(CONCAT('%', :projectName, '%')) OR " +
      "LOWER(p.projectShortName) LIKE LOWER(CONCAT('%', :projectName, '%')))")
  Page<ProjectJpa> findByProjectNameContainingIgnoreCase(@Param("projectName") String projectName,
      Pageable pageable);

  @Query("SELECT COUNT(p) FROM ProjectJpa p")
  long countAllProjects();

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.status != 'DELETED'")
  long countAllNotDeletedProjects();

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.status = :status")
  long countByStatus(@Param("status") ProjectStatus.Status status);

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.status != 'DELETED'")
  long countByStatusNotDeleted();

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.votingAgendaStatus = :votingAgendaStatus")
  long countByVotingAgendaStatus(@Param("votingAgendaStatus") VotingAgendaStatus votingAgendaStatus);

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.votingAgendaStatus != 'DELETED'")
  long countByVotingAgendaNotDeleted();

  @Query("""
      SELECT p
      FROM ProjectJpa p
      WHERE p.status = :status
        AND p.step = :step
        AND p.startDate <= :triggerTime
      """)
  List<ProjectJpa> findProjectsReadyForRegistration(@Param("status") ProjectStatus.Status status,
      @Param("step") ProjectStep.Step step, @Param("triggerTime") LocalDateTime triggerTime);

  @Query("SELECT COUNT(ga) FROM GrantApplicationJpa ga WHERE ga.project.id = :projectId")
  long countParticipantsByProjectId(@Param("projectId") Integer projectId);

  @Query("SELECT MAX(p.projectCode) FROM ProjectJpa p WHERE p.organizationCode = :org AND p.fiscalYear = :year")
  String findMaxCodeByOrgAndYear(@Param("org") String org, @Param("year") Integer year);

  Page<ProjectJpa> findAllByStatusNot(ProjectStatus.Status status, Pageable pageable);

  // Contract List queries - ดึงข้อมูลโครงการพร้อมค้นหา
  @Query("SELECT p FROM ProjectJpa p WHERE p.status != 'DELETED' " +
         "AND (:projectName IS NULL OR LOWER(p.projectFullName) LIKE LOWER(CONCAT('%', :projectName, '%'))) " +
         "AND (:contractStatus IS NULL OR p.contractStatus = :contractStatus)")
  Page<ProjectJpa> findContractsWithSearch(
      @Param("projectName") String projectName,
      @Param("contractStatus") ProjectStatus.ContractStatus contractStatus,
      Pageable pageable);

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.status != 'DELETED'")
  long countAllContractsNotDeleted();

  @Query("SELECT COUNT(p) FROM ProjectJpa p WHERE p.contractStatus = :contractStatus AND p.status != 'DELETED'")
  long countByContractStatus(@Param("contractStatus") ProjectStatus.ContractStatus contractStatus);
}
