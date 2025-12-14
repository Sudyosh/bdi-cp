package th.or.bdi.fund.service.approvalletter.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantDisbursementDynamicAnswerJpa;
import th.or.bdi.fund.entity.GrantDisbursementInstallmentJpa;
import th.or.bdi.fund.entity.GrantDisbursementPlanJpa;
import th.or.bdi.fund.entity.GrantDisbursementSubCategoryJpa;
import th.or.bdi.fund.entity.ProjectMapExpenseCategoryJpa;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;
import th.or.bdi.fund.service.admin.mapper.UserMapper;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.ProjectCandidatesResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DisbursementCategoryResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DisbursementRevisionResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DynamicFieldAnswerResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.InstallmentDisbursementResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.Step1Response;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.Step2Response;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubDisbursementCategoryResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubmitDisbursementResponse;
import th.or.bdi.fund.service.grantapplication.mapper.GrantApplicationMapper;
import th.or.bdi.fund.service.project.mapper.ProjectMapExpenseMapper;

public class ProjectApproveResultMapper {

        private ProjectApproveResultMapper() {
                throw new IllegalStateException("Utility class");
        }

        public static ProjectCandidatesResponse mapToProjectCandidatesResponse(GrantApplicationJpa grantApplication,
                        Language projectGrantName, long totalScore) {
                return ProjectCandidatesResponse.builder()
                                .grantApplication(GrantApplicationMapper.mapToResponse(grantApplication,
                                                projectGrantName))
                                .totalScore(totalScore)
                                .build();
        }

        public static SubmitDisbursementResponse mapToSubmitDisbursementResponse(
                        GrantDisbursementPlanJpa disbursementPlan) {
                return SubmitDisbursementResponse.builder()
                                .id(disbursementPlan.getId())
                                .step1(mapToStep1Response(disbursementPlan))
                                .step2(mapToStep2Response(disbursementPlan.getDynamicAnswers()))
                                .draft(disbursementPlan.getDraft())
                                .submittedAt(disbursementPlan.getSubmittedAt())
                                .createdAt(disbursementPlan.getCreatedAt())
                                .updatedAt(disbursementPlan.getUpdatedAt())
                                .build();
        }

        public static DisbursementRevisionResponse mapToDisbursementRevisionResponse(String step,
                        GrantDisbursementPlanJpa disbursementPlan) {

                return DisbursementRevisionResponse.builder()
                                .step(step)
                                .step1(mapToStep1Response(disbursementPlan))
                                .step2(mapToStep2Response(disbursementPlan.getDynamicAnswers()))
                                .build();
        }

        public static Step1Response mapToStep1Response(GrantDisbursementPlanJpa disbursementPlan) {

                List<GrantDisbursementInstallmentJpa> installments = disbursementPlan.getInstallments();
                UserResponse reviewedBy = disbursementPlan.getReviewedBy() != null
                                ? UserMapper.toResponse(disbursementPlan.getReviewedBy())
                                : null;

                Language status = disbursementPlan.getStatus() != null
                                ? new Language(disbursementPlan.getStatus().name(),
                                                disbursementPlan.getStatus().getDescription())
                                : null;
                return Step1Response.builder()
                                .installmentDisbursements(installments.stream()
                                                .map(ProjectApproveResultMapper::mapToInstallmentDisbursementResponse)
                                                .collect(Collectors.toList()))
                                .status(status)
                                .reviewedAt(disbursementPlan.getReviewedAt())
                                .reviewerComment(disbursementPlan.getReviewerComment())
                                .reviewedBy(reviewedBy)
                                .revisionDueDate(disbursementPlan.getRevisionDueDate())
                                .build();
        }

        public static InstallmentDisbursementResponse mapToInstallmentDisbursementResponse(
                        GrantDisbursementInstallmentJpa installment) {
                // กลุ่ม subCategories ตาม expenseCategory
                List<DisbursementCategoryResponse> disbursementCategories = installment.getExpenseCategories().stream()
                                .map(expenseCategory -> {
                                        List<GrantDisbursementSubCategoryJpa> categorySubCategories = installment
                                                        .getSubCategoriesByExpenseCategory(expenseCategory);
                                        return mapToDisbursementCategoryResponse(categorySubCategories,
                                                        expenseCategory);
                                })
                                .collect(Collectors.toList());

                return InstallmentDisbursementResponse.builder()
                                .deliverDate(installment.getDeliverDate())
                                .totalSupportAmount(installment.getTotalSupportAmount())
                                .disbursementCategories(disbursementCategories)
                                .build();
        }

        public static DisbursementCategoryResponse mapToDisbursementCategoryResponse(
                        List<GrantDisbursementSubCategoryJpa> subCategories,
                        ProjectMapExpenseCategoryJpa expenseCategory) {
                return DisbursementCategoryResponse.builder()
                                .totalSupportAmount(subCategories.stream()
                                                .reduce(BigDecimal.ZERO,
                                                                (sum, subCategory) -> sum
                                                                                .add(subCategory.getSupportAmount()),
                                                                BigDecimal::add))
                                .disbursementCategory(ProjectMapExpenseMapper.mapToResponse(expenseCategory))
                                .subDisbursements(subCategories.stream()
                                                .map(ProjectApproveResultMapper::mapToSubDisbursementResponse)
                                                .collect(Collectors.toList()))
                                .build();
        }

        public static SubDisbursementCategoryResponse mapToSubDisbursementResponse(
                        GrantDisbursementSubCategoryJpa subCategory) {
                return SubDisbursementCategoryResponse.builder()
                                .subCategoryName(subCategory.getSubCategoryName())
                                .supportAmount(subCategory.getSupportAmount())
                                .build();
        }

        public static Step2Response mapToStep2Response(List<GrantDisbursementDynamicAnswerJpa> dynamicAnswers) {
                return Step2Response.builder()
                                .dynamicFieldAnswers(dynamicAnswers.stream()
                                                .map(ProjectApproveResultMapper::mapToDynamicFieldAnswerResponse)
                                                .collect(Collectors.toList()))
                                .build();
        }

        public static DynamicFieldAnswerResponse mapToDynamicFieldAnswerResponse(
                        GrantDisbursementDynamicAnswerJpa dynamicAnswer) {
                UserResponse reviewedBy = dynamicAnswer.getReviewedBy() != null
                                ? UserMapper.toResponse(dynamicAnswer.getReviewedBy())
                                : null;

                Language status = dynamicAnswer.getStatus() != null
                                ? new Language(dynamicAnswer.getStatus().name(),
                                                dynamicAnswer.getStatus().getDescription())
                                : null;

                return DynamicFieldAnswerResponse.builder()
                                .fieldId(dynamicAnswer.getField().getId())
                                .answerFile(dynamicAnswer.getAnswerFile())
                                .status(status)
                                .reviewedAt(dynamicAnswer.getReviewedAt())
                                .reviewerComment(dynamicAnswer.getReviewerComment())
                                .reviewedBy(reviewedBy)
                                .revisionDueDate(dynamicAnswer.getRevisionDueDate())
                                .build();
        }
}
