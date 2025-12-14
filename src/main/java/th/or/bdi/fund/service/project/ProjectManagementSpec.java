package th.or.bdi.fund.service.project;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectSearchRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectManagementSpec {

    public Specification<ProjectJpa> findWithPagination(ProjectSearchRequest request) {
        List<Specification<ProjectJpa>> filters = new ArrayList<>();

        if (request.getProjectName() != null && !request.getProjectName().isBlank()) {
            String keyword = request.getProjectName().toLowerCase();
            filters.add((root, _, cb) -> cb.or(
                    cb.like(cb.lower(root.get("projectFullName")), "%" + keyword + "%"),
                    cb.like(cb.lower(root.get("projectShortName")), "%" + keyword + "%")));
        }

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            try {
                ProjectStatus.Status statusEnum = ProjectStatus.Status
                        .valueOf(request.getStatus().trim().toUpperCase());
                filters.add((root, _, cb) -> cb.equal(root.get("status"), statusEnum));
            } catch (IllegalArgumentException e) {
                // Invalid status value, skip this filter
                log.warn("Invalid project status value: {}", request.getStatus());
            }
        }

        if (request.getStartDate() != null) {
            filters.add((root, _, cb) -> cb.greaterThanOrEqualTo(root.get("startDate"), request.getStartDate()));

            filters.add((root, _, cb) -> cb.lessThanOrEqualTo(root.get("startDate"), request.getEndDate()));
        }

        if (request.getProjectType() != null) {
            filters.add((root, _, cb) -> cb.equal(root.get("projectType").get("id"), request.getProjectType()));
        }

        Specification<ProjectJpa> spec = Specification.allOf(filters);

        return spec;
    }
}
