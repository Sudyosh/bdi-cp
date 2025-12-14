package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ApplicationStep;
import th.or.bdi.fund.entity.ApplicationStepTrackingJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;

@Repository
public interface ApplicationStepTrackingRepository extends JpaRepository<ApplicationStepTrackingJpa, Long> {

        List<ApplicationStepTrackingJpa> findByGrantApplicationOrderByIdAsc(
                        GrantApplicationJpa grantApplication);

        Optional<ApplicationStepTrackingJpa> findByGrantApplicationAndStep(GrantApplicationJpa grantApplication,
                        ApplicationStep step);

        List<ApplicationStepTrackingJpa> findByGrantApplicationAndStatus(GrantApplicationJpa grantApplication,
                        ApplicationStatus status);

        Optional<ApplicationStepTrackingJpa> findByIdAndGrantApplicationId(Long id, Long grantApplicationId);

        @Query("SELECT ast FROM ApplicationStepTrackingJpa ast WHERE ast.grantApplication = :grantApplication AND ast.step = :step ORDER BY ast.submittedAt DESC")
        Optional<ApplicationStepTrackingJpa> findLatestByGrantApplicationAndStep(
                        @Param("grantApplication") GrantApplicationJpa grantApplication,
                        @Param("step") ApplicationStep step);

        @Query("SELECT ast FROM ApplicationStepTrackingJpa ast WHERE ast.grantApplication = :grantApplication ORDER BY ast.step, ast.submittedAt DESC")
        List<ApplicationStepTrackingJpa> findLatestByGrantApplicationGroupByStep(
                        @Param("grantApplication") GrantApplicationJpa grantApplication);

        boolean existsByGrantApplicationAndStepAndStatus(GrantApplicationJpa grantApplication, ApplicationStep step,
                        ApplicationStatus status);
}
