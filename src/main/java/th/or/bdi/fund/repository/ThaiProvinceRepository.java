package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.ThaiProvinceJpa;

@Repository
public interface ThaiProvinceRepository extends JpaRepository<ThaiProvinceJpa, Long> {

}
