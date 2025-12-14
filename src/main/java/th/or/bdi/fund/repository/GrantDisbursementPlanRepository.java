package th.or.bdi.fund.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import th.or.bdi.fund.entity.GrantDisbursementPlanJpa;

public interface GrantDisbursementPlanRepository extends JpaRepository<GrantDisbursementPlanJpa, Long> {

    @Query("SELECT d FROM GrantDisbursementPlanJpa d WHERE d.grantApplication.id = :applicationId")
    Optional<GrantDisbursementPlanJpa> findByGrantApplicationId(@Param("applicationId") Long applicationId);

}
