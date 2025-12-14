package th.or.bdi.fund.service.project.mapper;

import th.or.bdi.fund.entity.ExpenseCategoryJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.entity.ProjectMapExpenseCategoryJpa;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectMapExpenseCategoryRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectMapExpenseCategoryResponse;

public class ProjectMapExpenseMapper {
    public ProjectMapExpenseMapper() {
    }

    public static void applyToExisting(ProjectMapExpenseCategoryJpa existing,
            ProjectMapExpenseCategoryRequest request) {
        existing.setCategory(ExpenseCategoryJpa.referenceOf(request.getExpenseCategoryId()));
        existing.setSupportPerCategoryPercent(request.getSupportPerCategoryPercent());
        existing.setMaxSupportAmount(request.getMaxSupportAmount());
        existing.setBdiSupportPercent(request.getBdiSupportPercent());
    }

    public static ProjectMapExpenseCategoryJpa mapToJpa(ProjectJpa project,
            ProjectMapExpenseCategoryRequest request) {
        return ProjectMapExpenseCategoryJpa.create(
                project,
                ExpenseCategoryJpa.referenceOf(request.getExpenseCategoryId()),
                request.getSupportPerCategoryPercent(),
                request.getMaxSupportAmount(),
                request.getBdiSupportPercent());
    }

    public static ProjectMapExpenseCategoryResponse mapToResponse(ProjectMapExpenseCategoryJpa category) {
        return new ProjectMapExpenseCategoryResponse(
                category.getId(),
                category.getCategory().getName(),
                category.getSupportPerCategoryPercent(),
                category.getMaxSupportAmount(),
                category.getBdiSupportPercent());
    }
}
