package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ProjectRegistrationModeJpa;

public interface ProjectRegistrationModeRepository extends JpaRepository<ProjectRegistrationModeJpa, Long> {

    List<ProjectRegistrationModeJpa> findByProjects_Id(Integer projectId);

    void deleteByProjects_Id(Integer projectId);

}
