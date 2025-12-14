package th.or.bdi.fund.service.approvalletter.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectMapExpenseCategoryResponse;

public class SubmitDisbursementDto {
    @Value
    @Builder
    public static class SubmitDisbursementRequest {
        private Long id;
        private Step1 step1;
        private Step2 step2;
        private boolean draft;
    }

    @Value
    @Builder
    public static class Step1 {
        private List<InstallmentDisbursement> installmentDisbursements;
    }

    @Value
    @Builder
    public static class Step2 {
        private List<DynamicFieldAnswerRequest> dynamicFieldAnswers;
    }

    @Value
    @Builder
    public static class DynamicFieldAnswerRequest {
        private Long fieldId;
        private Long answerFileId;
    }

    @Value
    @Builder
    public static class InstallmentDisbursement {
        private LocalDate deliverDate;
        private List<DisbursementCategory> disbursementCategories;
    }

    @Value
    @Builder
    public static class DisbursementCategory {
        private Long disbursementId;
        private List<SubDisbursementCategory> subDisbursements;
    }

    @Value
    @Builder
    public static class SubDisbursementCategory {
        private String subCategoryName;
        private double supportAmount;
    }

    @Value
    @Builder
    public static class SubmitDisbursementResponse {
        private Long id;
        private Step1Response step1;
        private Step2Response step2;
        private boolean draft;
        private LocalDateTime submittedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Value
    @Builder
    public static class Step1Response {
        private List<InstallmentDisbursementResponse> installmentDisbursements;
        private Language status;
        private LocalDateTime reviewedAt;
        private String reviewerComment;
        private UserResponse reviewedBy;
        private LocalDateTime revisionDueDate;
    }

    @Value
    @Builder
    public static class Step2Response {
        private List<DynamicFieldAnswerResponse> dynamicFieldAnswers;
    }

    @Value
    @Builder
    public static class InstallmentDisbursementResponse {
        private LocalDate deliverDate;
        private BigDecimal totalSupportAmount;
        private List<DisbursementCategoryResponse> disbursementCategories;
    }

    @Value
    @Builder
    public static class DisbursementCategoryResponse {
        private BigDecimal totalSupportAmount;
        private ProjectMapExpenseCategoryResponse disbursementCategory;
        private List<SubDisbursementCategoryResponse> subDisbursements;
    }

    @Value
    @Builder
    public static class SubDisbursementCategoryResponse {
        private String subCategoryName;
        private BigDecimal supportAmount;
    }

    @Value
    @Builder
    public static class DynamicFieldAnswerResponse {
        private Long fieldId;
        private FileUploadJobJpa answerFile;
        private Language status;
        private LocalDateTime reviewedAt;
        private String reviewerComment;
        private UserResponse reviewedBy;
        private LocalDateTime revisionDueDate;
    }

    @Value
    @Builder
    public static class DisbursementRevisionResponse {
        private String step;
        private Step1Response step1;
        private Step2Response step2;
    }
}
