package th.or.bdi.fund.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.GrantWithdrawalJpa;

@Repository
public interface GrantWithdrawalRepository extends JpaRepository<GrantWithdrawalJpa, Long> {
        List<GrantWithdrawalJpa> findByGrantApplication_Id(Long grantApplicationId);

        // find last withdrawal
        @Query("SELECT w FROM GrantWithdrawalJpa w WHERE w.grantApplication.id = :grantApplicationId ORDER BY w.createdAt DESC LIMIT 1")
        Optional<GrantWithdrawalJpa> findLastWithdrawalByGrantApplicationId(
                        @Param("grantApplicationId") Long grantApplicationId);

        @Query("SELECT w FROM GrantWithdrawalJpa w WHERE w.id = :withdrawalId AND w.grantApplication.id = :grantApplicationId")
        Optional<GrantWithdrawalJpa> findByIdAndGrantApplicationId(@Param("withdrawalId") Long withdrawalId,
                        @Param("grantApplicationId") Long grantApplicationId);

        @Query("SELECT w FROM GrantWithdrawalJpa w WHERE w.grantApplication.id = :grantApplicationId")
        Page<GrantWithdrawalJpa> findByGrantApplicationId(Long grantApplicationId, Pageable pageable);
}
