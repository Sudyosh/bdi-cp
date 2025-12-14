package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.BDIAccIndustryTypeJpa;

@Repository
public interface BDIAccIndustryTypeRepository extends JpaRepository<BDIAccIndustryTypeJpa, Integer> {

}
