package th.or.bdi.fund.service.selectedcandidate.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.CandidateStatus;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.EntityType;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.ApplicationStepTrackingJpa;
import th.or.bdi.fund.entity.BDIAccBusinessTypeJpa;
import th.or.bdi.fund.entity.BDIAccIndustryTypeJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.ContractListItemResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.DocumentReviewResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.ProjectInfoResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.RegistrationDataResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.SelectedCandidateListResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.SelectionDetailResponse;

public class SelectedCandidateMapper {

    private SelectedCandidateMapper() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Map ProjectJpa to ProjectInfoResponse
     */
    public static ProjectInfoResponse mapToProjectInfoResponse(ProjectJpa project) {
        if (project == null) {
            return null;
        }

        // ดึง registration modes จาก project
        List<String> registrationModes = project.getProjectRegistrationModes() != null
                ? project.getProjectRegistrationModes().stream()
                        .map(rm -> rm.getModeNameTH())
                        .collect(Collectors.toList())
                : List.of();

        Language status = project.getContractStatus() != null
                ? new Language(project.getContractStatus().name(), project.getContractStatus().getDescription())
                : null;

        return ProjectInfoResponse.builder()
                .projectId(project.getId())
                .projectCode(project.getProjectCode())
                .projectTypeName(project.getProjectType() != null ? project.getProjectType().getTypeName() : null)
                .registrationModes(registrationModes)
                .projectFullName(project.getProjectFullName())
                .projectShortName(project.getProjectShortName())
                .status(status)
                .build();
    }

    /**
     * Map GrantApplicationJpa to SelectedCandidateListResponse
     */
    public static SelectedCandidateListResponse mapToSelectedCandidateListResponse(
            GrantApplicationJpa application, Long rowNumber) {
        if (application == null) {
            return null;
        }

        // กำหนด registrant name ตาม registration mode
        String registrantName = getRegistrantName(application);

        // กำหนด registration mode
        Language registrationMode = getRegistrationModeLanguage(application);

        // กำหนด status จาก submitDocumentStatus หรือ applicationStatus
        CandidateStatus candidateStatus = getCandidateStatus(application);
        Language status = new Language(candidateStatus.name(), candidateStatus.getDescription());

        // กำหนดว่าสามารถตรวจสอบได้หรือไม่
        Boolean canReview = canReview(application);

        return SelectedCandidateListResponse.builder()
                .rowNumber(rowNumber)
                .applicationId(application.getId())
                .projectId(application.getProject() != null ? application.getProject().getId() : null)
                .userId(application.getUser() != null ? application.getUser().getId() : null)
                .companyId(application.getCompany() != null ? application.getCompany().getId() : null)
                .applicationCode(application.getApplicationCode())
                .projectName(application.getProject() != null ? application.getProject().getProjectFullName() : null)
                .registrantName(registrantName)
                .registrationMode(registrationMode)
                .status(status)
                .statusColor(candidateStatus.getColor())
                .canReview(canReview)
                .updatedAt(application.getUpdatedAt())
                .build();
    }

    /**
     * ดึงชื่อผู้ลงทะเบียนตาม registration mode
     */
    private static String getRegistrantName(GrantApplicationJpa application) {
        if (application.getRegistrationMode() == null) {
            return null;
        }

        if (EntityType.LEGAL_ENTITY.name().equals(application.getRegistrationMode())) {
            // นิติบุคคล - ใช้ชื่อบริษัท
            if (application.getCompany() != null) {
                return application.getCompany().getCompanyNameTh() != null
                        ? application.getCompany().getCompanyNameTh()
                        : application.getCompany().getCompanyName();
            }
        }

        // บุคคลธรรมดา - ใช้ชื่อ user
        if (application.getUser() != null) {
            return application.getUser().getDisplayName();
        }

        return null;
    }

    /**
     * แปลง registration mode เป็น Language
     */
    private static Language getRegistrationModeLanguage(GrantApplicationJpa application) {
        if (application.getRegistrationMode() == null) {
            return null;
        }

        try {
            EntityType entityType = EntityType.valueOf(application.getRegistrationMode());
            return new Language(entityType.name(), entityType.getDescription());
        } catch (IllegalArgumentException e) {
            return new Language(application.getRegistrationMode(), application.getRegistrationMode());
        }
    }

    /**
     * กำหนด CandidateStatus จาก submitDocumentStatus หรือ applicationStatus
     */
    private static CandidateStatus getCandidateStatus(GrantApplicationJpa application) {
        // ถ้ามี submitDocumentStatus ให้ใช้
        if (application.getSubmitDocumentStatus() != null) {
            return CandidateStatus.fromSubmitDocumentStatus(application.getSubmitDocumentStatus());
        }

        // ถ้าไม่มี submitDocumentStatus แสดงว่ายังรอเอกสาร
        return CandidateStatus.PENDING_DOCUMENT;
    }

    /**
     * กำหนดว่าสามารถตรวจสอบได้หรือไม่
     * - สถานะ รอเอกสาร, ยืนยันสละสิทธิ์, ทำสัญญาเสร็จสิ้น -> ไม่สามารถตรวจสอบได้
     */
    private static Boolean canReview(GrantApplicationJpa application) {
        ApplicationStatus.SubmitDocumentStatus submitStatus = application.getSubmitDocumentStatus();

        // ถ้ายังไม่มี submitDocumentStatus -> ไม่สามารถตรวจสอบ (รอเอกสาร)
        if (submitStatus == null) {
            return false;
        }

        // สถานะที่ไม่สามารถตรวจสอบได้
        return switch (submitStatus) {
            case SUBMIT_DOCUMENT_PENDING_DOCUMENT -> false;
            case SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL -> false;
            case CONTRACT_COMPLETED -> false;
            default -> true;
        };
    }

    // ================== Selection Detail Mappers ==================

    /**
     * Map GrantApplicationJpa to SelectionDetailResponse
     */
    public static SelectionDetailResponse mapToSelectionDetailResponse(GrantApplicationJpa application) {
        if (application == null) {
            return null;
        }

        RegistrationDataResponse registrationData = mapToRegistrationDataResponse(application);
        List<DocumentReviewResponse> documents = mapToDocumentReviewResponses(application);
        List<ContractListItemResponse> contracts = mapToContractListItemResponses(application);

        return SelectionDetailResponse.builder()
                .applicationId(application.getId())
                .projectId(application.getProject() != null ? application.getProject().getId() : null)
                .userId(application.getUser() != null ? application.getUser().getId() : null)
                .companyId(application.getCompany() != null ? application.getCompany().getId() : null)
                .applicationCode(application.getApplicationCode())
                .registrationData(registrationData)
                .documents(documents)
                .contracts(contracts)
                .build();
    }

    /**
     * Map GrantApplicationJpa to RegistrationDataResponse
     */
    public static RegistrationDataResponse mapToRegistrationDataResponse(GrantApplicationJpa application) {
        if (application == null) {
            return null;
        }

        // ประเภทผู้รับทุน
        Language granteeType = getRegistrationModeLanguage(application);

        // ชื่อโครงการ
        String projectNameTh = application.getProject() != null ? application.getProject().getProjectFullName() : null;
        String projectNameEn = application.getProject() != null ? application.getProject().getProjectShortName() : null;
        String projectShortName = application.getProject() != null ? application.getProject().getProjectShortName()
                : null;

        // ข้อมูลบริษัท
        String taxId = null;
        String operationArea = null;
        if (application.getCompany() != null) {
            taxId = application.getCompany().getTaxId();
            operationArea = buildOperationArea(application);
        }

        // ประเภทธุรกิจ
        String businessType = getBusinessTypeNames(application.getBusinessTypes());
        String subBusinessType = getSubBusinessTypeNames(application.getSubBusinessTypes());

        // Tech Sector
        Language techSector = null;
        if (application.getTechSector() != null) {
            techSector = new Language(
                    application.getTechSector().name(),
                    application.getTechSector().getDescription());
        }

        return RegistrationDataResponse.builder()
                .granteeType(granteeType)
                .projectNameTh(projectNameTh)
                .projectNameEn(projectNameEn)
                .operationArea(operationArea)
                .projectShortName(projectShortName)
                .taxId(taxId)
                .businessType(businessType)
                .subBusinessType(subBusinessType)
                .techSector(techSector)
                .projectDescription(application.getProjectDescription())
                .build();
    }

    /**
     * Map ApplicationStepTrackingJpa list to DocumentReviewResponse list
     */
    public static List<DocumentReviewResponse> mapToDocumentReviewResponses(GrantApplicationJpa application) {
        if (application == null || application.getApplicationStepTrackings() == null) {
            return List.of();
        }

        List<DocumentReviewResponse> responses = new ArrayList<>();
        int rowNumber = 1;

        for (ApplicationStepTrackingJpa tracking : application.getApplicationStepTrackings()) {
            DocumentStatus status = tracking.getStatus() != null ? tracking.getStatus() : DocumentStatus.PENDING_DOCUMENT;
            Language statusLanguage = new Language(status.name(), status.getDescription());

            responses.add(DocumentReviewResponse.builder()
                    .documentId(tracking.getId())
                    .rowNumber(rowNumber++)
                    .documentName(tracking.getStep() != null ? tracking.getStep().getDescription() : "เอกสาร")
                    .submittedAt(tracking.getSubmittedAt())
                    .status(statusLanguage)
                    .statusColor(SelectedCandidateDto.getDocumentStatusColor(status))
                    .projectManagerReviewer(tracking.getReviewedBy() != null
                            ? tracking.getReviewedBy().getDisplayName()
                            : null)
                    .projectManagerReviewedAt(tracking.getReviewedAt())
                    .legalReviewer(null) // จะต้องดึงจาก entity อื่นถ้ามี
                    .legalReviewedAt(null)
                    .fileId(null) // จะต้องดึงจาก applicationDocuments ถ้าต้องการ
                    .canAction(canActionOnDocument(status))
                    .build());
        }

        return responses;
    }

    /**
     * Map to ContractListItemResponse list
     * Note: ตอนนี้ยังไม่มี Contract entity โดยเฉพาะ จึงใช้ข้อมูลจาก application
     */
    public static List<ContractListItemResponse> mapToContractListItemResponses(GrantApplicationJpa application) {
        if (application == null) {
            return List.of();
        }

        // TODO: เมื่อมี Contract entity จริงๆ ให้แก้ไขให้ดึงข้อมูลจาก entity นั้น
        // ตอนนี้สร้าง mock data ตาม submitDocumentStatus
        List<ContractListItemResponse> contracts = new ArrayList<>();

        // ถ้ามี submitDocumentStatus ที่เกี่ยวข้องกับ contract
        if (application.getSubmitDocumentStatus() != null) {
            ApplicationStatus.SubmitDocumentStatus status = application.getSubmitDocumentStatus();

            // สร้างรายการสัญญาตามสถานะ
            if (isContractRelatedStatus(status)) {
                Language contractStatus = new Language(status.name(), status.getDescription());
                String statusColor = getContractStatusColor(status);

                contracts.add(ContractListItemResponse.builder()
                        .contractId(application.getId())
                        .rowNumber(1)
                        .contractName("สัญญาการรับทุน")
                        .submittedAt(application.getUpdatedAt())
                        .status(contractStatus)
                        .statusColor(statusColor)
                        .projectManagerReviewer(null)
                        .projectManagerReviewedAt(null)
                        .legalReviewer(null)
                        .legalReviewedAt(null)
                        .directorReviewer(null)
                        .directorReviewedAt(null)
                        .fileId(null)
                        .canAction(canActionOnContract(status))
                        .build());
            }
        }

        return contracts;
    }

    /**
     * Build operation area from company
     */
    private static String buildOperationArea(GrantApplicationJpa application) {
        if (application.getCompany() == null) {
            return null;
        }

        StringBuilder area = new StringBuilder();
        var company = application.getCompany();

        if (company.getSubdistrict() != null && !company.getSubdistrict().isBlank()) {
            area.append(company.getSubdistrict());
        }
        if (company.getDistrict() != null && !company.getDistrict().isBlank()) {
            if (!area.isEmpty())
                area.append(" ");
            area.append(company.getDistrict());
        }
        if (company.getCity() != null && !company.getCity().isBlank()) {
            if (!area.isEmpty())
                area.append(" ");
            area.append(company.getCity());
        }

        return area.isEmpty() ? null : area.toString();
    }

    /**
     * Get business type names as comma-separated string
     */
    private static String getBusinessTypeNames(Set<BDIAccBusinessTypeJpa> businessTypes) {
        if (businessTypes == null || businessTypes.isEmpty()) {
            return null;
        }
        return businessTypes.stream()
                .map(bt -> bt.getType() != null ? bt.getType() : "")
                .filter(name -> !name.isBlank())
                .collect(Collectors.joining(", "));
    }

    /**
     * Get sub-business type names as comma-separated string
     */
    private static String getSubBusinessTypeNames(Set<BDIAccIndustryTypeJpa> subBusinessTypes) {
        if (subBusinessTypes == null || subBusinessTypes.isEmpty()) {
            return null;
        }
        return subBusinessTypes.stream()
                .map(st -> st.getType() != null ? st.getType() : "")
                .filter(name -> !name.isBlank())
                .collect(Collectors.joining(", "));
    }

    /**
     * Check if status is contract related
     */
    private static boolean isContractRelatedStatus(ApplicationStatus.SubmitDocumentStatus status) {
        return switch (status) {
            case CONTRACT_WAIR_FOR_SIGNOFF,
                    CONTRACT_PENDING_REVIEW,
                    CONTRACT_RETURNED_FOR_REVISION,
                    CONTRACT_PASSED_REVIEW,
                    CONTRACT_COMPLETED -> true;
            default -> false;
        };
    }

    /**
     * Get contract status color
     */
    private static String getContractStatusColor(ApplicationStatus.SubmitDocumentStatus status) {
        if (status == null) {
            return "#A1A1A1";
        }
        return switch (status) {
            case CONTRACT_WAIR_FOR_SIGNOFF -> "#A1A1A1";
            case CONTRACT_PENDING_REVIEW -> "#EC920E";
            case CONTRACT_RETURNED_FOR_REVISION -> "#FF4A4B";
            case CONTRACT_PASSED_REVIEW -> "#364B96";
            case CONTRACT_COMPLETED -> "#63BE00";
            default -> "#A1A1A1";
        };
    }

    /**
     * Check if can action on document
     */
    private static Boolean canActionOnDocument(DocumentStatus status) {
        if (status == null) {
            return false;
        }
        return switch (status) {
            case PENDING_REVIEW -> true;
            case RETURNED_FOR_REVISION -> true;
            default -> false;
        };
    }

    /**
     * Check if can action on contract
     */
    private static Boolean canActionOnContract(ApplicationStatus.SubmitDocumentStatus status) {
        if (status == null) {
            return false;
        }
        return switch (status) {
            case CONTRACT_PENDING_REVIEW -> true;
            case CONTRACT_RETURNED_FOR_REVISION -> true;
            default -> false;
        };
    }
}
