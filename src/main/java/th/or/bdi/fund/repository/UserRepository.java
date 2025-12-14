package th.or.bdi.fund.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import th.or.bdi.fund.entity.BDIAccCompanyJpa;
import th.or.bdi.fund.entity.BDIUserJpa;

public interface UserRepository extends JpaRepository<BDIUserJpa, Long> {

    @org.springframework.data.jpa.repository.Query("""
            SELECT cm.company
            FROM BDIAccCompanyMemberJpa cm
            WHERE cm.userId = :userId
            """)
    Optional<BDIAccCompanyJpa> findCompanyByUserId(@Param("userId") Long userId);
}
