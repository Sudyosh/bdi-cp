package th.or.bdi.fund.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import th.or.bdi.fund.entity.ExpenseCategoryJpa;

import java.util.List;

public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategoryJpa, Long> {
    List<ExpenseCategoryJpa> findAllByIsDeletedFalse();
}
