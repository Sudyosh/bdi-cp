package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.VotingAgendaItemUserId;
import th.or.bdi.fund.entity.VotingAgendaItemUserJpa;

@Repository
public interface VotingAgendaItemUserRepository extends JpaRepository<VotingAgendaItemUserJpa, VotingAgendaItemUserId> {

    @Query("SELECT vaiu FROM VotingAgendaItemUserJpa vaiu WHERE vaiu.votingAgendaItem.id = :votingAgendaItemId AND vaiu.user.id = :userId")
    Optional<VotingAgendaItemUserJpa> findByVotingAgendaItem_IdAndUser_Id(
            @Param("votingAgendaItemId") Long votingAgendaItemId,
            @Param("userId") Long userId);

    @Query("SELECT vaiu FROM VotingAgendaItemUserJpa vaiu WHERE vaiu.votingAgendaItem.id = :votingAgendaItemId")
    List<VotingAgendaItemUserJpa> findByVotingAgendaItem_Id(@Param("votingAgendaItemId") Long votingAgendaItemId);
}
