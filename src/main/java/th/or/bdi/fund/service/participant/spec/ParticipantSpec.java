package th.or.bdi.fund.service.participant.spec;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import th.or.bdi.fund.entity.BDIAccCompanyMemberJpa;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.service.participant.dto.ParticipantDto.ParticipantSearchRequest;

@Service
public class ParticipantSpec {
    public Specification<GrantApplicationJpa> searchParticipant(Integer projectId, ParticipantSearchRequest request) {
        List<Specification<GrantApplicationJpa>> filters = new ArrayList<>();

        if (request.getStatus() != null) {
            filters.add((root, _, cb) -> cb.equal(root.get("applicationStatus"), request.getStatus()));
        }

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            // ค้นหาจากชื่อบริษัท หรือชื่อผู้สมัคร
            filters.add((root, query, cb) -> {
                Join<GrantApplicationJpa, BDIUserJpa> userJoin = root.join("user", JoinType.LEFT);

                // ใช้ subquery เพื่อ join กับ BDIAccCompanyMemberJpa
                var subquery = query.subquery(String.class);
                var memberRoot = subquery.from(BDIAccCompanyMemberJpa.class);
                var companyJoin = memberRoot.join("company", JoinType.LEFT);

                subquery.select(companyJoin.get("companyName"))
                        .where(cb.and(
                                cb.equal(memberRoot.get("userId"), userJoin.get("id")),
                                cb.like(companyJoin.get("companyName"), "%" + request.getSearch() + "%")));

                var subqueryTh = query.subquery(String.class);
                var memberRootTh = subqueryTh.from(BDIAccCompanyMemberJpa.class);
                var companyJoinTh = memberRootTh.join("company", JoinType.LEFT);

                subqueryTh.select(companyJoinTh.get("companyNameTh"))
                        .where(cb.and(
                                cb.equal(memberRootTh.get("userId"), userJoin.get("id")),
                                cb.like(companyJoinTh.get("companyNameTh"), "%" + request.getSearch() + "%")));

                return cb.or(
                        cb.like(userJoin.get("displayName"), "%" + request.getSearch() + "%"),
                        cb.exists(subquery),
                        cb.exists(subqueryTh));
            });

        }

        return Specification.allOf(filters).and((root, _, cb) -> cb.equal(root.get("project").get("id"), projectId));
    }
}
