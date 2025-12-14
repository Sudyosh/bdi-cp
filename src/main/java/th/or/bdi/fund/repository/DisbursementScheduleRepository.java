package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.DisbursementScheduleJpa;

public interface DisbursementScheduleRepository extends JpaRepository<DisbursementScheduleJpa, Long> {

}
