package th.or.bdi.fund.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import th.or.bdi.fund.entity.BDIAccCompanyMemberJpa;

@Repository
public interface BDIAccCompanyMemberRepository extends JpaRepository<BDIAccCompanyMemberJpa, Long> {

    List<BDIAccCompanyMemberJpa> findByUserId(Long userId);

    BDIAccCompanyMemberJpa findByUserIdAndCompany_Id(Long userId, Long companyId);

    @Query("SELECT cm FROM BDIAccCompanyMemberJpa cm WHERE cm.userId = :userId " +
            "AND cm.requestWaiting = 0 AND cm.status = 2 " +
            "AND cm.company.status = 1 AND cm.company.companyStatus = 1")
    List<BDIAccCompanyMemberJpa> findByUserIdCompanyActive(Long userId);

}
