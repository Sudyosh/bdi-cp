package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import th.or.bdi.fund.entity.ApplicationFormAnswersJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;

public interface ApplicationFormAnswersRepository extends JpaRepository<ApplicationFormAnswersJpa, Long> {

        @Query("SELECT a FROM ApplicationFormAnswersJpa a WHERE a.field.id = :fieldId")
        ApplicationFormAnswersJpa findByFieldId(@Param("fieldId") Long fieldId);

        @Query("SELECT a FROM ApplicationFormAnswersJpa a WHERE a.grantApplication = :grantApplication")
        List<ApplicationFormAnswersJpa> findByGrantApplication(
                        @Param("grantApplication") GrantApplicationJpa grantApplication);

        @Query("SELECT a FROM ApplicationFormAnswersJpa a WHERE a.field.id IN :fieldIds AND a.grantApplication.user.id = :userId AND a.grantApplication.project.id = :projectId ORDER BY a.field.displayOrder")
        List<ApplicationFormAnswersJpa> findByFieldIdsAndUserIdAndProjectId(@Param("fieldIds") List<Long> fieldIds,
                        @Param("userId") Long userId, @Param("projectId") Integer projectId);

        void deleteByGrantApplication(GrantApplicationJpa grantApplication);

        @Query("SELECT a FROM ApplicationFormAnswersJpa a WHERE a.field.fieldName = 'ชื่อโครงการ (ภาษาไทย)' " +
                        " AND a.grantApplication.id = :grantApplicationId " +
                        " AND a.field.formSection = :formSection")
        Optional<ApplicationFormAnswersJpa> findGrantApplicationThaiNameByGrantApplicationId(
                        @Param("grantApplicationId") Long grantApplicationId, @Param("formSection") String formSection);

        @Query("SELECT a FROM ApplicationFormAnswersJpa a WHERE a.field.fieldName = 'ชื่อโครงการ (ภาษาอังกฤษ)' " +
                        " AND a.grantApplication.id = :grantApplicationId " +
                        " AND a.field.formSection = :formSection")
        Optional<ApplicationFormAnswersJpa> findGrantApplicationEnglishNameByGrantApplicationId(
                        @Param("grantApplicationId") Long grantApplicationId, @Param("formSection") String formSection);

        @Query("SELECT a FROM ApplicationFormAnswersJpa a WHERE a.field.id = :fieldId AND a.grantApplication.id = :grantApplicationId")
        Optional<ApplicationFormAnswersJpa> findByFieldIdAndGrantApplicationId(@Param("fieldId") Long fieldId,
                        @Param("grantApplicationId") Long grantApplicationId);
}
