package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.ProjectJpa;

public interface ProjectParticipantRepository extends JpaRepository<GrantApplicationJpa, Long> {

    @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.project = :project AND ga.user.id = :userId")
    Optional<GrantApplicationJpa> findByProjectAndUserId(@Param("project") ProjectJpa project,
            @Param("userId") Long userId);

    @Query("SELECT ga FROM GrantApplicationJpa ga WHERE ga.user.id = :userId")
    List<GrantApplicationJpa> findByUserId(@Param("userId") Long userId);
}
