package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ProjectSupportFundJpa;

public interface ProjectSupportFundRepository extends JpaRepository<ProjectSupportFundJpa, Long> {
    ProjectSupportFundJpa findByProject_Id(Integer projectId);

    void deleteByProject_Id(Integer projectId);
}
