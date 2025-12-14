package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ProjectTypeJpa;

public interface ProjectTypeRepository extends JpaRepository<ProjectTypeJpa, Integer> {
}
