package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ApplicationDocumentJpa;

public interface ApplicationDocumentRepository extends JpaRepository<ApplicationDocumentJpa, Long> {

    List<ApplicationDocumentJpa> findByGrantApplication_Id(Long grantApplicationId);

    void deleteByGrantApplication_Id(Long grantApplicationId);
}
