package th.or.bdi.fund.service.grantapplication.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ApplicationStep;
import th.or.bdi.fund.domain.valueobject.EntityType;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.TechSector;
import th.or.bdi.fund.entity.BDIAccBusinessTypeJpa;
import th.or.bdi.fund.entity.BDIAccCompanyJpa;
import th.or.bdi.fund.entity.BDIAccIndustryTypeJpa;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;
import th.or.bdi.fund.service.grantapplication.dto.ApplicationStepTracking.StepTrackingResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldResponse;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.GivenScoreResponse;

public class GrantApplicationDto {

    @Value
    @Builder
    public static class GrantApplicationRequest {
        private Long grantApplicationId; // สำหรับอัพเดทข้อมูลเดิม (optional)
        private Integer projectId;

        @NotNull(message = "error.application.registration_mode_required")
        private EntityType registrationMode;

        private Long companyId;

        @Valid
        private GrantApplicationStep1Request step1;
        @Valid
        private GrantApplicationStep2Request step2;
        @Valid
        private GrantApplicationStep3Request step3;

        private boolean submitImmediately; // true = ส่งเลย, false = บันทึกร่าง
    }

    @Value
    @Builder
    public static class GrantApplicationStep1Request {
        private List<DynamicFieldAnswerRequest> dynamicFieldAnswers;

        public boolean isEmpty() {
            return (dynamicFieldAnswers == null || dynamicFieldAnswers.isEmpty());
        }
    }

    @Value
    @Builder
    public static class GrantApplicationStep2Request {
        @NotNull(message = "error.application.business_type_required")
        private Set<Integer> businessTypeIds;

        @NotNull(message = "error.application.sub_business_type_required")
        private Set<Integer> subBusinessTypeIds;

        @NotNull(message = "error.application.tech_sector_required")
        private TechSector techSector;
    }

    @Value
    @Builder
    public static class GrantApplicationStep3Request {
        private String projectDescription;
        private Long projectPresentFileId;
    }

    @Value
    @Builder
    public static class DynamicFieldAnswerRequest {
        private Long fieldId;
        private String answerText;
    }

    @Value
    @Builder
    public static class DocumentRequest {
        private Long requiredFieldId;
        private Long fileId;
    }

    @Value
    @Builder
    public static class GrantApplicationResponse {
        private Long id;
        private String applicationCode;
        private Language projectGrantName;
        private String eSarabun;
        private LocalDateTime eSarabunDate;
        private FileUploadJobJpa approvalDocument;
        private UserResponse user;
        private ProjectResponse project;
        private Language registrationMode;
        private Language applicationStatus;
        private Language submitDocumentStatus;
        private String suggestion;
        private LocalDateTime submittedAt;
        private LocalDateTime registeredAt;
        private LocalDateTime updatedAt;
    }

    @Value
    @Builder
    public static class ApplicationStepResponse {
        private Long id;
        private Integer projectId;
        private Language projectGrantName;
        private String applicationCode;
        private Language currentStatus;
        private Language status;
        private Language submitDocumentStatus;
        private Language disbursementStatus;
        private String suggestion;
        private Language registrationMode;
        private BDIAccCompanyJpa company;
        private ApplicationStep1Response step1;
        private ApplicationStep2Response step2;
        private ApplicationStep3Response step3;
        private LocalDateTime submittedAt;
        private LocalDateTime registeredAt;
        private LocalDateTime updatedAt;
    }

    @Value
    @Builder
    public static class ApplicationStep1Response {
        private List<ProjectDynamicFieldResponse> dynamicFields;
        private StepTrackingResponse stepTracking;
    }

    @Value
    @Builder
    public static class ApplicationStep2Response {
        private Set<BDIAccBusinessTypeJpa> businessTypes;
        private Set<BDIAccIndustryTypeJpa> subBusinessTypes;
        private TechSector techSector;
        private StepTrackingResponse stepTracking;
    }

    @Value
    @Builder
    public static class ApplicationStep3Response {
        private String projectDescription;
        private StepTrackingResponse descriptionTracking;

        private FileUploadJobJpa projectPresentDocument;
        private StepTrackingResponse documentTracking;
    }

    @Value
    @Builder
    public static class DynamicFieldAnswerResponse {
        private Long id;
        private Long fieldId;
        private String fieldName;
        private String fieldLabel;
        private String fieldType;
        private String answerText;
    }

    @Value
    @Builder
    public static class ApplicationDocumentResponse {
        private Long id;
        private Long grantApplicationId;
        private ProjectDynamicFieldResponse field;
    }

    @Value
    @Builder
    public static class ApplicationSearchRequest {
        private Integer projectId;
        private ApplicationStatus.Status status;
        private ApplicationStep step;
    }

    @Value
    @Builder
    public static class GrantApplicationCountByStatusResponse {
        private Language status;
        private int projects;
        private int pendingProjects;

    }

    @Value
    @Builder
    public static class GrantApplicationScoreResponse {
        private GrantApplicationResponse grantApplication;
        private List<GivenScoreResponse> scores;
    }

    @Value
    @Builder
    public static class RegisterInfomationResponse {
        private Long grantApplicationId;
        private Language registrationMode;
        private BDIAccCompanyJpa company;
        private BDIUserJpa user;
    }

}
