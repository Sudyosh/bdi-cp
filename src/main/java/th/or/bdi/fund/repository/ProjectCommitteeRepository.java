package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ProjectCommitteeJpa;

public interface ProjectCommitteeRepository extends JpaRepository<ProjectCommitteeJpa, Long> {
    List<ProjectCommitteeJpa> findByProject_Id(Integer projectId);

    List<ProjectCommitteeJpa> findByProject_IdAndCommitteeType(Integer projectId, String type);

    void deleteByProject_Id(Integer projectId);

    void deleteByProject_IdAndCommitteeType(Integer projectId, String committeeType);
}
