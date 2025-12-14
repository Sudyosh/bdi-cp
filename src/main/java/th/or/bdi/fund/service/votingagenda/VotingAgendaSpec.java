package th.or.bdi.fund.service.votingagenda;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.entity.VotingAgendaItemJpa;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaGroupDto.VotingAgendaParticipantSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaGroupDto.VotingAgendaProjectSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemSearchRequest;

@Slf4j
@Component
public class VotingAgendaSpec {

    public Specification<VotingAgendaItemJpa> searchVotingAgendaItems(VotingAgendaItemSearchRequest request) {
        List<Specification<VotingAgendaItemJpa>> filters = new ArrayList<>();

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            String searchLower = "%" + request.getSearch().toLowerCase() + "%";
            filters.add((root, _, cb) -> cb.like(cb.lower(root.get("title")), searchLower));
        }

        if (request.getStatus() != null) {
            VotingAgendaStatus filterStatus = request.getStatus();
            if (filterStatus == VotingAgendaStatus.WAITING_FOR_MEETING) {
                filters.add((root, _, cb) -> cb.or(
                        cb.equal(root.get("status"), VotingAgendaStatus.APPOINTMENT_COMPLETED),
                        cb.equal(root.get("status"), VotingAgendaStatus.PENDING_VOTING)));
            } else {
                filters.add((root, _, cb) -> cb.equal(root.get("status"), filterStatus));
            }
        }

        if (request.getUserId() != null) {
            filters.add((root, _, cb) -> {
                Join<Object, Object> directorsJoin = root.join("directors", JoinType.LEFT);
                Join<Object, Object> userJoin = directorsJoin.join("user", JoinType.LEFT);
                return cb.equal(userJoin.get("id"), request.getUserId());
            });
        }

        return Specification.allOf(filters);
    }

    public Specification<ProjectJpa> searchProjects(VotingAgendaProjectSearchRequest request) {
        List<Specification<ProjectJpa>> filters = new ArrayList<>();

        if (request.getProjectName() != null && !request.getProjectName().isBlank()) {
            String keyword = request.getProjectName().toLowerCase();
            filters.add((root, _, cb) -> cb.or(
                    cb.like(cb.lower(root.get("projectFullName")), "%" + keyword + "%"),
                    cb.like(cb.lower(root.get("projectShortName")), "%" + keyword + "%")));
        }

        if (request.getStatus() != null) {
            filters.add((root, _, cb) -> cb.equal(root.get("votingAgendaStatus"), request.getStatus()));
        }
        Specification<ProjectJpa> spec = Specification.allOf(filters);

        return spec;
    }

    public Specification<GrantApplicationJpa> searchParticipants(Integer projectId,
            VotingAgendaParticipantSearchRequest request) {
        return (root, _, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Join with project (always needed for filtering by projectId or name)
            Join<ProjectJpa, GrantApplicationJpa> projectJoin = root.join("project", JoinType.LEFT);

            // Filter by project ID
            predicates.add(cb.equal(projectJoin.get("id"), projectId));

            // Optional: Filter by application status
            if (request.getStatus() != null) {
                predicates.add(cb.equal(root.get("applicationStatus"), request.getStatus()));
            } else {
                List<ApplicationStatus.Status> statuses = Arrays.asList(ApplicationStatus.Status.PENDING_REVIEW,
                        ApplicationStatus.Status.DOCUMENTS_COMPLETED,
                        ApplicationStatus.Status.RETURNED_FOR_REVISION,
                        ApplicationStatus.Status.INCONSISTENT_ATTRIBUTES,
                        ApplicationStatus.Status.CONFIRM_WITHDRAWAL,
                        ApplicationStatus.Status.WITHDRAWN,
                        ApplicationStatus.Status.DELETED);
                predicates.add(cb.in(root.get("applicationStatus")).value(statuses));
            }

            // Optional: Search by project name (short or full)
            if (request.getSearch() != null && !request.getSearch().isBlank()) {
                String searchLower = "%" + request.getSearch().toLowerCase() + "%";
                Predicate namePredicate = cb.or(
                        cb.like(cb.lower(projectJoin.get("projectFullName")), searchLower),
                        cb.like(cb.lower(projectJoin.get("projectShortName")), searchLower));
                predicates.add(namePredicate);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // spec count by status and userId
    public Specification<VotingAgendaItemJpa> countByStatusAndUserId(VotingAgendaStatus status, Long userId) {
        if (userId != null) {
            return (root, _, cb) -> {
                Join<Object, Object> directorsJoin = root.join("directors", JoinType.LEFT);
                Join<Object, Object> userJoin = directorsJoin.join("user", JoinType.LEFT);
                return cb.and(cb.equal(root.get("status"), status), cb.equal(userJoin.get("id"), userId));
            };
        } else {
            return (root, _, cb) -> cb.equal(root.get("status"), status);
        }
    }
}
