package th.or.bdi.fund.service.approvalletter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.NotificationResultStatus;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.ProjectApprovalResultSearchRequest;

@Slf4j
@Component
public class ProjectApprovalSpec {
    public Specification<ProjectJpa> searchProject(ProjectApprovalResultSearchRequest request) {
        List<Specification<ProjectJpa>> filters = new ArrayList<>();

        filters.add((root, _, cb) -> cb.isNotNull(root.get("notificationResultStatus")));

        if (request.getProjectName() != null && !request.getProjectName().isBlank()) {
            String keyword = request.getProjectName().toLowerCase();
            filters.add((root, _, cb) -> cb.or(
                    cb.like(cb.lower(root.get("projectFullName")), "%" + keyword + "%"),
                    cb.like(cb.lower(root.get("projectShortName")), "%" + keyword + "%")));
        }

        if (request.getStatus() != null && !request.getStatus().isBlank())

        {
            filters.add((root, _, cb) -> cb.equal(root.get("notificationResultStatus"), request.getStatus()));
        }

        return Specification.allOf(filters);
    }

    public Specification<ProjectJpa> countByNotificationResultStatus(NotificationResultStatus status) {
        return (root, _, cb) -> cb.equal(root.get("notificationResultStatus"), status);
    }

    public Specification<GrantApplicationJpa> searchProjectCandidates(Integer projectId) {

        return (root, _, cb) -> cb.equal(root.get("project.id"), projectId);
    }
}
