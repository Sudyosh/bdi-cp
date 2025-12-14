package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ProjectDocumentJpa;

public interface ProjectDocumentRepository extends JpaRepository<ProjectDocumentJpa, Long> {
    List<ProjectDocumentJpa> findByProject_Id(Integer projectId);

    void deleteByProject_Id(Integer projectId);
}
