package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import th.or.bdi.fund.entity.ProjectDynamicFieldJpa;
import th.or.bdi.fund.entity.ProjectJpa;

public interface ProjectDynamicFieldRepository extends JpaRepository<ProjectDynamicFieldJpa, Long> {

    @Query("SELECT f FROM ProjectDynamicFieldJpa f WHERE f.project = :project AND f.isRequired = true ORDER BY f.displayOrder")
    List<ProjectDynamicFieldJpa> findByProjectAndIsRequiredTrue(@Param("project") ProjectJpa project);

    @Query("SELECT f FROM ProjectDynamicFieldJpa f WHERE f.project = :project ORDER BY f.displayOrder")
    List<ProjectDynamicFieldJpa> findByProject(@Param("project") ProjectJpa project);

    List<ProjectDynamicFieldJpa> findByProject_Id(Integer projectId);

    List<ProjectDynamicFieldJpa> findByProject_IdAndFormSection(Integer projectId, String section);

    void deleteByProject_Id(Integer projectId);
}
