package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.ApprovalLetterJpa;

@Repository
public interface ApprovalLetterRepository extends JpaRepository<ApprovalLetterJpa, Long> {

    List<ApprovalLetterJpa> findAllByOrderByCreatedAtDesc();

    Optional<ApprovalLetterJpa> findById(Long id);
}
