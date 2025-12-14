package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.BDIAccBusinessTypeJpa;

@Repository
public interface BDIAccBusinessTypeRepository extends JpaRepository<BDIAccBusinessTypeJpa, Integer> {

}
