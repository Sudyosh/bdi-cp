package th.or.bdi.fund.service.grantapplication.mapper;

import java.util.List;

import th.or.bdi.fund.domain.valueobject.ApplicationStep;
import th.or.bdi.fund.domain.valueobject.EntityType;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus.SubmitDocumentStatus;
import th.or.bdi.fund.entity.BDIAccCompanyJpa;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.service.admin.mapper.UserMapper;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationDocumentResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationStep1Response;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationStep2Response;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationStep3Response;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationStepResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.RegisterInfomationResponse;
import th.or.bdi.fund.service.project.mapper.ProjectDynamicFieldMapper;
import th.or.bdi.fund.service.project.mapper.ProjectMapper;

public final class GrantApplicationMapper {
        private GrantApplicationMapper() {
                throw new IllegalStateException("Utility class");
        }

        public static ApplicationStep1Response mapToStep1Response(GrantApplicationJpa grantApplication) {
                return ApplicationStep1Response.builder()
                                .dynamicFields(grantApplication.getApplicationFormAnswers().stream()
                                                .map(ProjectDynamicFieldMapper::mapToResponse)
                                                .toList())
                                .stepTracking(ApplicationStepTrackingMapper.mapToStepTrackingResponse(grantApplication
                                                .getApplicationStepTrackings().stream()
                                                .filter(stepTracking -> stepTracking
                                                                .getStep() == ApplicationStep.DYNAMIC_FIELDS)
                                                .findFirst()
                                                .orElse(null)))
                                .build();
        }

        public static ApplicationStep2Response mapToStep2Response(GrantApplicationJpa grantApplication) {
                return ApplicationStep2Response.builder()
                                .businessTypes(grantApplication.getBusinessTypes())
                                .subBusinessTypes(grantApplication.getSubBusinessTypes())
                                .techSector(grantApplication.getTechSector())
                                .stepTracking(ApplicationStepTrackingMapper.mapToStepTrackingResponse(grantApplication
                                                .getApplicationStepTrackings().stream()
                                                .filter(stepTracking -> stepTracking
                                                                .getStep() == ApplicationStep.BUSINESS_TYPE)
                                                .findFirst()
                                                .orElse(null)))
                                .build();
        }

        public static ApplicationStep3Response mapToStep3Response(GrantApplicationJpa grantApplication,
                        List<ApplicationDocumentResponse> documents) {
                return ApplicationStep3Response.builder()
                                .projectDescription(grantApplication.getProjectDescription())
                                .projectPresentDocument(grantApplication.getProjectPresentDocument())
                                .descriptionTracking(
                                                ApplicationStepTrackingMapper.mapToStepTrackingResponse(grantApplication
                                                                .getApplicationStepTrackings().stream()
                                                                .filter(stepTracking -> stepTracking
                                                                                .getStep() == ApplicationStep.DESCRIPTION)
                                                                .findFirst()
                                                                .orElse(null)))
                                .documentTracking(
                                                ApplicationStepTrackingMapper.mapToStepTrackingResponse(grantApplication
                                                                .getApplicationStepTrackings().stream()
                                                                .filter(stepTracking -> stepTracking
                                                                                .getStep() == ApplicationStep.DOCUMENTS)
                                                                .findFirst()
                                                                .orElse(null)))
                                .build();
        }

        public static ApplicationStepResponse mapToResponse(GrantApplicationJpa grantApplication,
                        Language projectGrantName,
                        List<ApplicationDocumentResponse> documents) {

                ApplicationStep1Response step1 = mapToStep1Response(grantApplication);

                ApplicationStep2Response step2 = mapToStep2Response(grantApplication);

                ApplicationStep3Response step3 = mapToStep3Response(grantApplication, documents);

                Language registrationMode = new Language(
                                EntityType.valueOf(grantApplication.getRegistrationMode()).name(),
                                EntityType.valueOf(grantApplication.getRegistrationMode()).getDescription());

                Language currentStatus = null;
                if (grantApplication.getCurrentStatus() != null) {
                        currentStatus = new Language(grantApplication.getCurrentStatus().name(),
                                        grantApplication.getCurrentStatus().getDescription());
                }
                Language status = new Language(grantApplication.getApplicationStatus().name(),
                                grantApplication.getApplicationStatus().getDescription());

                Language submitDocumentStatus = null;
                if (grantApplication.getSubmitDocumentStatus() != null) {
                        submitDocumentStatus = new Language(grantApplication.getSubmitDocumentStatus().name(),
                                        grantApplication.getSubmitDocumentStatus().getDescription());
                }

                Language disbursementStatus = null;
                if (grantApplication.getDisbursementStatus() != null) {
                        disbursementStatus = new Language(grantApplication.getDisbursementStatus().name(),
                                        grantApplication.getDisbursementStatus().getDescription());
                }

                return ApplicationStepResponse.builder()
                                .id(grantApplication.getId())
                                .applicationCode(grantApplication.getApplicationCode())
                                .currentStatus(currentStatus)
                                .status(status)
                                .submitDocumentStatus(submitDocumentStatus)
                                .disbursementStatus(disbursementStatus)
                                .projectId(grantApplication.getProject().getId())
                                .projectGrantName(projectGrantName)
                                .suggestion(grantApplication.getSuggestion())
                                .registrationMode(registrationMode)
                                .company(grantApplication.getCompany())
                                .step1(step1)
                                .step2(step2)
                                .step3(step3)
                                .submittedAt(grantApplication.getSubmittedAt())
                                .registeredAt(grantApplication.getRegisteredAt())
                                .updatedAt(grantApplication.getUpdatedAt())
                                .build();
        }

        public static GrantApplicationResponse mapToResponse(GrantApplicationJpa grantApplication,
                        Language projectGrantName) {

                Language registrationMode = new Language(
                                EntityType.valueOf(grantApplication.getRegistrationMode()).name(),
                                EntityType.valueOf(grantApplication.getRegistrationMode()).getDescription());

                GrantApplicationResponse.GrantApplicationResponseBuilder b = GrantApplicationResponse.builder()
                                .id(grantApplication.getId())
                                .applicationCode(grantApplication.getApplicationCode())
                                .eSarabun(grantApplication.getESarabun())
                                .eSarabunDate(grantApplication.getESarabunDate())
                                .approvalDocument(grantApplication.getApprovalDocument())
                                .projectGrantName(projectGrantName)
                                .user(UserMapper.toResponse(grantApplication.getUser()))
                                .project(ProjectMapper.mapToResponse(grantApplication.getProject()))
                                .registrationMode(registrationMode)
                                .applicationStatus(new Language(grantApplication.getApplicationStatus().name(),
                                                grantApplication.getApplicationStatus().getDescription()))
                                .suggestion(grantApplication.getSuggestion())
                                .submittedAt(grantApplication.getSubmittedAt())
                                .registeredAt(grantApplication.getRegisteredAt())
                                .updatedAt(grantApplication.getUpdatedAt());

                if (grantApplication.getSubmitDocumentStatus() != null) {
                        b.submitDocumentStatus(new Language(grantApplication.getSubmitDocumentStatus().name(),
                                        grantApplication.getSubmitDocumentStatus().getDescription()));
                }
                return b.build();
        }

        public static GrantApplicationResponse mapToResponseWithMaskSubmitDocumentStatus(
                        GrantApplicationJpa grantApplication,
                        Language projectGrantName) {

                Language registrationMode = new Language(
                                EntityType.valueOf(grantApplication.getRegistrationMode()).name(),
                                EntityType.valueOf(grantApplication.getRegistrationMode()).getDescription());

                GrantApplicationResponse.GrantApplicationResponseBuilder b = GrantApplicationResponse.builder()
                                .id(grantApplication.getId())
                                .applicationCode(grantApplication.getApplicationCode())
                                .eSarabun(grantApplication.getESarabun())
                                .eSarabunDate(grantApplication.getESarabunDate())
                                .approvalDocument(grantApplication.getApprovalDocument())
                                .projectGrantName(projectGrantName)
                                .user(UserMapper.toResponse(grantApplication.getUser()))
                                .project(ProjectMapper.mapToResponse(grantApplication.getProject()))
                                .registrationMode(registrationMode)
                                .applicationStatus(new Language(grantApplication.getApplicationStatus().name(),
                                                grantApplication.getApplicationStatus().getDescription()))
                                .suggestion(grantApplication.getSuggestion())
                                .submittedAt(grantApplication.getSubmittedAt())
                                .registeredAt(grantApplication.getRegisteredAt())
                                .updatedAt(grantApplication.getUpdatedAt());

                if (grantApplication.getSubmitDocumentStatus() != null) {
                        if (grantApplication.getSubmitDocumentStatus()
                                        .equals(SubmitDocumentStatus.CONTRACT_PASSED_REVIEW)) {
                                Language submitStatus = new Language(
                                                SubmitDocumentStatus.CONTRACT_PENDING_REVIEW.name(),
                                                SubmitDocumentStatus.CONTRACT_PENDING_REVIEW.getDescription());
                                b.submitDocumentStatus(submitStatus);
                        } else {
                                Language submitStatus = new Language(grantApplication.getSubmitDocumentStatus().name(),
                                                grantApplication.getSubmitDocumentStatus().getDescription());
                                b.submitDocumentStatus(submitStatus);
                        }
                }
                return b.build();
        }

        public static RegisterInfomationResponse mapToResponse(GrantApplicationJpa g,
                        Language rm,
                        BDIAccCompanyJpa c,
                        BDIUserJpa u) {

                return RegisterInfomationResponse.builder()
                                .grantApplicationId(g.getId())
                                .registrationMode(rm)
                                .company(c)
                                .user(u)
                                .build();

        }

}
