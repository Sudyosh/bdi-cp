package th.or.bdi.fund.service.selectedcandidate.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.ApplicationStepTrackingJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantDisbursementInstallmentJpa;
import th.or.bdi.fund.entity.GrantDisbursementPlanJpa;
import th.or.bdi.fund.entity.GrantDisbursementSubCategoryJpa;
import th.or.bdi.fund.entity.ProjectMapExpenseCategoryJpa;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.DocumentItemResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.ExpenseCategoryItemResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.InstallmentResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.ReviewPageResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.SubCategoryItemResponse;

public class ReviewMapper {

    private ReviewMapper() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Map to ReviewPageResponse
     */
    public static ReviewPageResponse mapToReviewPageResponse(
            GrantApplicationJpa application,
            GrantDisbursementPlanJpa disbursementPlan,
            String selectedDocumentType) {

        // Map installments
        List<InstallmentResponse> installments = new ArrayList<>();
        if (disbursementPlan != null && disbursementPlan.getInstallments() != null) {
            int installmentNumber = 1;
            // Calculate total support amount for percentage calculation
            BigDecimal totalAmount = disbursementPlan.getInstallments().stream()
                    .map(GrantDisbursementInstallmentJpa::getTotalSupportAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            for (GrantDisbursementInstallmentJpa inst : disbursementPlan.getInstallments()) {
                installments.add(mapToInstallmentResponse(inst, installmentNumber++, totalAmount));
            }
        }

        // Map documents (sidebar)
        List<DocumentItemResponse> documents = mapToDocumentItemResponses(application, disbursementPlan,
                selectedDocumentType);

        // Financial plan status
        Language financialPlanStatus = null;
        String financialPlanStatusColor = "#A1A1A1";
        if (disbursementPlan != null && disbursementPlan.getStatus() != null) {
            financialPlanStatus = new Language(
                    disbursementPlan.getStatus().name(),
                    disbursementPlan.getStatus().getDescription());
            financialPlanStatusColor = ReviewDto.getStatusColor(disbursementPlan.getStatus().name());
        }

        return ReviewPageResponse.builder()
                .installments(installments)
                .documents(documents)
                .financialPlanStatus(financialPlanStatus)
                .financialPlanStatusColor(financialPlanStatusColor)
                .build();
    }

    /**
     * Map installment to InstallmentResponse
     */
    public static InstallmentResponse mapToInstallmentResponse(
            GrantDisbursementInstallmentJpa installment,
            int installmentNumber,
            BigDecimal totalAmount) {

        if (installment == null) {
            return null;
        }

        // Calculate percentage
        BigDecimal percentage = BigDecimal.ZERO;
        if (totalAmount != null && totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            percentage = installment.getTotalSupportAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalAmount, 0, RoundingMode.HALF_UP);
        }

        // Group subCategories by expenseCategory
        List<ExpenseCategoryItemResponse> categories = mapToExpenseCategoryItemResponses(installment);

        return InstallmentResponse.builder()
                .installmentId(installment.getId())
                .installmentNumber(installmentNumber)
                .percentage(percentage)
                .deliverDate(installment.getDeliverDate())
                .maxSupportAmount(installment.getTotalSupportAmount())
                .categories(categories)
                .build();
    }

    /**
     * Map to ExpenseCategoryItemResponse list
     */
    public static List<ExpenseCategoryItemResponse> mapToExpenseCategoryItemResponses(
            GrantDisbursementInstallmentJpa installment) {

        if (installment == null || installment.getSubCategories() == null) {
            return List.of();
        }

        // Group by expenseCategory
        Map<Long, List<GrantDisbursementSubCategoryJpa>> groupedByCategory = installment.getSubCategories().stream()
                .collect(Collectors.groupingBy(sub -> sub.getExpenseCategory().getId()));

        List<ExpenseCategoryItemResponse> categories = new ArrayList<>();
        int categoryNumber = 1;

        for (Map.Entry<Long, List<GrantDisbursementSubCategoryJpa>> entry : groupedByCategory.entrySet()) {
            List<GrantDisbursementSubCategoryJpa> subCategories = entry.getValue();
            if (subCategories.isEmpty())
                continue;

            ProjectMapExpenseCategoryJpa expenseCategory = subCategories.get(0).getExpenseCategory();

            // Map subCategories
            List<SubCategoryItemResponse> subCategoryResponses = new ArrayList<>();
            int subCategoryNumber = 1;

            // Calculate total requested amount for this category
            BigDecimal totalRequestedAmount = subCategories.stream()
                    .map(GrantDisbursementSubCategoryJpa::getSupportAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            for (GrantDisbursementSubCategoryJpa subCat : subCategories) {
                subCategoryResponses.add(SubCategoryItemResponse.builder()
                        .subCategoryId(subCat.getId())
                        .subCategoryCode(categoryNumber + "." + subCategoryNumber)
                        .categoryName(subCat.getSubCategoryName() != null ? subCat.getSubCategoryName()
                                : expenseCategory.getCategory().getName())
                        .supportPerCategoryPercent(expenseCategory.getSupportPerCategoryPercent())
                        .maxSupportAmount(expenseCategory.getMaxSupportAmount())
                        .bdiSupportPercent(expenseCategory.getBdiSupportPercent())
                        .requestedAmount(subCat.getSupportAmount())
                        .totalRequestedAmount(totalRequestedAmount)
                        .build());
                subCategoryNumber++;
            }

            categories.add(ExpenseCategoryItemResponse.builder()
                    .categoryId(expenseCategory.getId())
                    .categoryNumber(categoryNumber)
                    .subCategories(subCategoryResponses)
                    .build());

            categoryNumber++;
        }

        return categories;
    }

    /**
     * Map to DocumentItemResponse list
     */
    public static List<DocumentItemResponse> mapToDocumentItemResponses(
            GrantApplicationJpa application,
            GrantDisbursementPlanJpa disbursementPlan,
            String selectedDocumentType) {

        List<DocumentItemResponse> documents = new ArrayList<>();

        // แผนการเงิน (Financial Plan)
        DocumentStatus financialPlanStatus = disbursementPlan != null ? disbursementPlan.getStatus() : null;
        Language financialPlanStatusLang = financialPlanStatus != null
                ? new Language(financialPlanStatus.name(), financialPlanStatus.getDescription())
                : new Language("PENDING_DOCUMENT", "รอเอกสาร");

        documents.add(DocumentItemResponse.builder()
                .documentId(disbursementPlan != null ? disbursementPlan.getId() : null)
                .documentName("แผนการเงิน")
                .status(financialPlanStatusLang)
                .statusColor(ReviewDto.getStatusColor(financialPlanStatusLang.getEn()))
                .isSelected("FINANCIAL_PLAN".equals(selectedDocumentType))
                .documentType("FINANCIAL_PLAN")
                .build());

        // Application step trackings (เอกสารอื่นๆ)
        if (application != null && application.getApplicationStepTrackings() != null) {
            List<ApplicationStepTrackingJpa> sortedTrackings = application.getApplicationStepTrackings().stream()
                    .sorted(Comparator.comparing(ApplicationStepTrackingJpa::getId))
                    .toList();

            int docNumber = 1;
            for (ApplicationStepTrackingJpa tracking : sortedTrackings) {
                DocumentStatus status = tracking.getStatus() != null ? tracking.getStatus()
                        : DocumentStatus.PENDING_DOCUMENT;
                Language statusLang = new Language(status.name(), status.getDescription());
                String docType = "DOCUMENT_" + docNumber;

                documents.add(DocumentItemResponse.builder()
                        .documentId(tracking.getId())
                        .documentName("เอกสารที่ " + docNumber)
                        .status(statusLang)
                        .statusColor(ReviewDto.getStatusColor(status.name()))
                        .isSelected(docType.equals(selectedDocumentType))
                        .documentType(docType)
                        .build());

                docNumber++;
            }
        }

        return documents;
    }
}
