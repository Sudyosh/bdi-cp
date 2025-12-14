package th.or.bdi.fund.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.entity.VotingAgendaItemJpa;

@Repository
public interface VotingAgendaItemRepository extends
                JpaRepository<VotingAgendaItemJpa, Long>, JpaSpecificationExecutor<VotingAgendaItemJpa> {

        @Query("SELECT vai FROM VotingAgendaItemJpa vai WHERE vai.project.id = :projectId ORDER BY vai.id ASC")
        List<VotingAgendaItemJpa> findByProjectId(@Param("projectId") Integer projectId);

        @Query("SELECT vai FROM VotingAgendaItemJpa vai WHERE vai.id = :votingAgendaItemId AND vai.project.id = :projectId")
        Optional<VotingAgendaItemJpa> findByIdAndProject_Id(@Param("votingAgendaItemId") Long votingAgendaItemId,
                        @Param("projectId") Integer projectId);

        @Query("SELECT vai FROM VotingAgendaItemJpa vai JOIN vai.directors ua WHERE vai.id = :votingAgendaItemId AND ua.user.id = :userId")
        Optional<VotingAgendaItemJpa> findByIdAndDirectors_UserId(@Param("votingAgendaItemId") Long votingAgendaItemId,
                        @Param("userId") Long userId);

        @Query("SELECT COUNT(vai) FROM VotingAgendaItemJpa vai WHERE vai.status = :status")
        long countByStatus(@Param("status") VotingAgendaStatus status);

        @Query("SELECT vai FROM VotingAgendaItemJpa vai WHERE vai.status = :status AND vai.meetingStartAt <= :currentTime")
        List<VotingAgendaItemJpa> findByStatusAndMeetingStartAtBefore(@Param("status") VotingAgendaStatus status,
                        @Param("currentTime") LocalDateTime currentTime);

        @Query("SELECT vai FROM VotingAgendaItemJpa vai WHERE vai.status = :status AND vai.certificationDueDate <= :currentTime")
        List<VotingAgendaItemJpa> findByStatusAndCertificationDueDateBefore(@Param("status") VotingAgendaStatus status,
                        @Param("currentTime") LocalDateTime currentTime);

        @Query("SELECT vai FROM VotingAgendaItemJpa vai WHERE vai.project.id = :projectId AND vai.isFinalScore = true")
        Optional<VotingAgendaItemJpa> findFinalVoteByProjectId(@Param("projectId") Integer projectId);

}
