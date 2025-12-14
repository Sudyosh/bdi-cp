package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ProjectMapExpenseCategoryJpa;

public interface ProjectMapExpenseCategoryRepository extends JpaRepository<ProjectMapExpenseCategoryJpa, Long> {
    List<ProjectMapExpenseCategoryJpa> findByProject_Id(Integer projectId);

    List<ProjectMapExpenseCategoryJpa> findByIdIn(List<Long> ids);

    void deleteByProject_Id(Integer projectId);
}
