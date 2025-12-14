package th.or.bdi.fund.service.project.mapper;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.Budget;
import th.or.bdi.fund.domain.valueobject.Capacity;
import th.or.bdi.fund.domain.valueobject.CommitteeType;
import th.or.bdi.fund.domain.valueobject.DateRange;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.OrganizationCodeEnum;
import th.or.bdi.fund.domain.valueobject.ProjectPermission;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.DisbursementScheduleJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.ProjectCommitteeJpa;
import th.or.bdi.fund.entity.ProjectDocumentJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.entity.ProjectRegistrationModeJpa;
import th.or.bdi.fund.entity.ProjectSupportFundJpa;
import th.or.bdi.fund.entity.ProjectTypeJpa;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleResponse;
import th.or.bdi.fund.service.project.dto.DisbursementScheduleDto.DisbursementScheduleRequest;
import th.or.bdi.fund.service.project.dto.DisbursementScheduleDto.DisbursementScheduleResponse;
import th.or.bdi.fund.service.project.dto.ProjectCommitteeDto.ProjectCommitteeResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDetailResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDocumentRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDocumentResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectMapExpenseCategoryResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ContractListResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectTypeResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectUpdateRequest;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldResponse;
import th.or.bdi.fund.service.project.dto.ProjectRegistrationModeDto.ProjectRegistrationModeResponse;
import th.or.bdi.fund.service.project.dto.ProjectSupportFundDto.ProjectSupportFundRequest;
import th.or.bdi.fund.service.project.dto.ProjectSupportFundDto.ProjectSupportFundResponse;

@Slf4j
public class ProjectMapper {
        private ProjectMapper() {
        }

        public static ProjectJpa toJpa(ProjectRequest req, ProjectTypeJpa type, String projectCode,
                        FileUploadJobJpa coverImage) {
                ProjectJpa project = new ProjectJpa(
                                type,
                                req.getOrganizationCode(),
                                projectCode,
                                req.getFiscalYear(),
                                req.getProjectFullName(),
                                req.getProjectShortName(),
                                req.getDescription(),
                                new DateRange(req.getStartDate(), req.getEndDate()),
                                new Capacity(req.getTotalQuota()),
                                new Budget(req.getBudget()),
                                req.getStatus(),
                                req.getScheduledPublishAt(),
                                coverImage);

                project.updateStepFromStatus();

                return project;
        }

        public static ProjectResponse mapToResponse(ProjectJpa p) {
                if (p == null)
                        return null;
                return ProjectResponse.builder()
                                .id(p.getId())
                                .projectType(ProjectTypeResponse.builder().id(p.getProjectType().getId())
                                                .typeName(p.getProjectType().getTypeName()).build())
                                .projectFullName(p.getProjectFullName())
                                .projectShortName(p.getProjectShortName())
                                .organizationCode(OrganizationCodeEnum.valueOf(p.getOrganizationCode()))
                                .projectCode(p.getProjectCode())
                                .fiscalYear(p.getFiscalYear())
                                .description(p.getDescription())
                                .startDate(p.getStartDate())
                                .endDate(p.getEndDate())
                                .totalQuota(p.getTotalQuota())
                                .status(p.getStatus() == null ? null
                                                : new Language(p.getStatus().toString(),
                                                                p.getStatus().getDescription()))
                                .step(p.getStep() == null ? null
                                                : new Language(p.getStep().toString(),
                                                                p.getStep().getDescription()))
                                .notificationResultStatus(p.getNotificationResultStatus() == null ? null
                                                : new Language(p.getNotificationResultStatus().name(),
                                                                p.getNotificationResultStatus().getDescription()))
                                .votingAgendaStatus(p.getVotingAgendaStatus() == null ? null
                                                : new Language(p.getVotingAgendaStatus().name(),
                                                                p.getVotingAgendaStatus().getDescription()))
                                .projectSupportFund(p.getProjectSupportFund() == null ? null
                                                : ProjectMapper.mapToResponse(p.getProjectSupportFund()))
                                .budget(p.getBudget())
                                .scheduledPublishAt(p.getScheduledPublishAt())
                                .coverImageFile(p.getCoverImage())
                                .createdAt(p.getCreatedAt())
                                .updatedAt(p.getUpdatedAt())
                                .participantCount(0L)
                                .build();
        }

        public static ProjectResponse mapToResponse(ProjectJpa p, Long participantCount) {
                if (p == null)
                        return null;
                return ProjectResponse.builder()
                                .id(p.getId())
                                .projectType(ProjectTypeResponse.builder().id(p.getProjectType().getId())
                                                .typeName(p.getProjectType().getTypeName()).build())
                                .projectFullName(p.getProjectFullName())
                                .projectShortName(p.getProjectShortName())
                                .projectCode(p.getProjectCode())
                                .description(p.getDescription())
                                .startDate(p.getStartDate())
                                .endDate(p.getEndDate())
                                .totalQuota(p.getTotalQuota())
                                .status(p.getStatus() == null ? null
                                                : new Language(p.getStatus().toString(),
                                                                p.getStatus().getDescription()))
                                .step(p.getStep() == null ? null
                                                : new Language(p.getStep().toString(),
                                                                p.getStep().getDescription()))
                                .votingAgendaStatus(p.getVotingAgendaStatus() == null ? null
                                                : new Language(p.getVotingAgendaStatus().name(),
                                                                p.getVotingAgendaStatus().getDescription()))
                                .notificationResultStatus(p.getNotificationResultStatus() == null ? null
                                                : new Language(p.getNotificationResultStatus().name(),
                                                                p.getNotificationResultStatus().getDescription()))
                                .registrationModes(p.getProjectRegistrationModes().stream()
                                                .map(ProjectMapper::mapToResponse).toList())
                                .budget(p.getBudget())
                                .scheduledPublishAt(p.getScheduledPublishAt())
                                .coverImageFile(p.getCoverImage())
                                .createdAt(p.getCreatedAt())
                                .updatedAt(p.getUpdatedAt())
                                .participantCount(participantCount)
                                .build();
        }

        public static ProjectDetailResponse mapToResponse(ProjectJpa p,
                        List<ProjectRegistrationModeResponse> rm,
                        List<ProjectDocumentResponse> ds,
                        List<ProjectCommitteeResponse> cs,
                        List<ProjectDynamicFieldResponse> fs,
                        ProjectSupportFundResponse sf,
                        List<ProjectMapExpenseCategoryResponse> exps,
                        ProjectDynamicFieldResponse progressReport,
                        ProjectDynamicFieldResponse closureApproval,
                        NotificationScheduleResponse paymentDueNotificationSchedule,
                        NotificationScheduleResponse contractNotificationSchedule,
                        Long participantCount) {
                return ProjectDetailResponse.builder()
                                .id(p.getId())
                                .projectType(ProjectTypeResponse.builder().id(p.getProjectType().getId())
                                                .typeName(p.getProjectType().getTypeName()).build())
                                .organizationCode(OrganizationCodeEnum.valueOf(p.getOrganizationCode()))
                                .projectCode(p.getProjectCode())
                                .fiscalYear(p.getFiscalYear())
                                .projectFullName(p.getProjectFullName())
                                .projectShortName(p.getProjectShortName())
                                .description(p.getDescription())
                                .startDate(p.getStartDate())
                                .endDate(p.getEndDate())
                                .totalQuota(p.getTotalQuota())
                                .status(p.getStatus() == null ? null
                                                : new Language(p.getStatus().toString(),
                                                                p.getStatus().getDescription()))
                                .step(p.getStep() == null ? null
                                                : new Language(p.getStep().toString(),
                                                                p.getStep().getDescription()))
                                .votingAgendaStatus(p.getVotingAgendaStatus() == null ? null
                                                : new Language(p.getVotingAgendaStatus().name(),
                                                                p.getVotingAgendaStatus().getDescription()))
                                .notificationResultStatus(p.getNotificationResultStatus() == null ? null
                                                : new Language(p.getNotificationResultStatus().name(),
                                                                p.getNotificationResultStatus().getDescription()))
                                .budget(p.getBudget())
                                .scheduledPublishAt(p.getScheduledPublishAt())
                                .coverImageFile(p.getCoverImage())
                                .createdAt(p.getCreatedAt())
                                .updatedAt(p.getUpdatedAt())
                                .projectDocuments(ds)
                                .projectSupportFund(sf)
                                .paymentDueNotificationSchedule(paymentDueNotificationSchedule)
                                .contractNotificationSchedule(contractNotificationSchedule)
                                .projectMapExpenseCategories(exps)
                                .projectProgressReport(progressReport)
                                .projectClosureApproval(closureApproval)
                                .reviewCommittee(cs.stream().filter(c -> CommitteeType.Type.REVIEW_COMMITTEE.toString()
                                                .equals(c.getCommitteeType()))
                                                .collect(Collectors.toList()))
                                .workingCommittee(cs.stream()
                                                .filter(c -> CommitteeType.Type.WORKING_COMMITTEE.toString()
                                                                .equals(c.getCommitteeType()))
                                                .collect(Collectors.toList()))
                                .projectManagers(cs.stream().filter(c -> CommitteeType.Type.PROJECT_MANAGER.toString()
                                                .equals(c.getCommitteeType()))
                                                .collect(Collectors.toList()))
                                .directorOfDepartments(cs.stream()
                                                .filter(c -> CommitteeType.Type.DIRECTOR_DEPARTMENT.toString()
                                                                .equals(c.getCommitteeType()))
                                                .collect(Collectors.toList()))
                                .registrationModes(rm)
                                .dynamicFields(fs)
                                .participantCount(participantCount)
                                .build();
        }

        public static void applyToExisting(ProjectJpa target, ProjectUpdateRequest req, ProjectTypeJpa type) {
                if (target == null || req == null)
                        return;
                target.setProjectType(type);
                target.setProjectFullName(req.getProjectFullName());
                target.setProjectShortName(req.getProjectShortName());
                target.setDescription(req.getDescription());
                target.setStartDate(req.getStartDate());
                target.setEndDate(req.getEndDate());
                target.setTotalQuota(req.getTotalQuota());
                target.setBudget(req.getBudget());
                target.setStatus(req.getStatus());
                target.setScheduledPublishAt(req.getScheduledPublishAt());
                target.setCoverImage((req.getCoverImageFileId() == null || req.getCoverImageFileId() == 0L) ? null
                                : FileUploadJobJpa.referenceOf(req.getCoverImageFileId()));

                // status is derived from publish status and schedule
                target.updateStepFromStatus();

        }

        public static ProjectDocumentJpa mapToDomain(Integer projectId, ProjectDocumentRequest document,
                        FileUploadJobJpa file) {
                return ProjectDocumentJpa.create(
                                document.getDocumentName(),
                                document.getDescription(),
                                file,
                                ProjectJpa.referenceOf(projectId),
                                document.getDisplayOrder());
        }

        public static ProjectDocumentResponse mapToResponse(ProjectDocumentJpa d) {
                if (d == null)
                        return null;
                return ProjectDocumentResponse.builder()
                                .id(d.getId())
                                .documentName(d.getDocumentName())
                                .description(d.getDescription())
                                .exampleFile(d.getFile())
                                .displayOrder(d.getDisplayOrder())
                                .build();
        }

        public static void applyToExisting(ProjectDocumentJpa existing, ProjectDocumentRequest document,
                        FileUploadJobJpa file) {
                if (existing == null)
                        return;
                existing.setDocumentName(document.getDocumentName());
                existing.setDescription(document.getDescription());
                existing.setFile(file);
                existing.setDisplayOrder(document.getDisplayOrder());
        }

        public static ProjectCommitteeJpa mapToDomain(Integer projectId, Long userId, CommitteeType.Type type,
                        Set<ProjectPermission> permissions) {

                return ProjectCommitteeJpa.create(
                                ProjectJpa.referenceOf(projectId),
                                BDIUserJpa.referenceOf(userId),
                                CommitteeType.of(type.toString()),
                                permissions);
        }

        public static ProjectCommitteeResponse mapToResponse(ProjectCommitteeJpa c) {
                java.util.Set<ProjectPermission> granted = c.getPermissions() == null ? java.util.Set.of()
                                : c.getPermissions();
                java.util.List<Language> permissionList = granted.stream()
                                .map(p -> new Language(p.name(), p.getDescription()))
                                .collect(Collectors.toList());

                return ProjectCommitteeResponse.builder()
                                .id(c.getId())
                                .user(c.getUser() == null ? null
                                                : th.or.bdi.fund.service.admin.mapper.UserMapper
                                                                .toResponse(c.getUser()))
                                .committeeType(c.getCommitteeType())
                                .permissions(permissionList)
                                .assignedAt(c.getAssignedAt())
                                .build();

        }

        public static ProjectRegistrationModeResponse mapToResponse(ProjectRegistrationModeJpa m) {
                return ProjectRegistrationModeResponse.builder()
                                .id(m.getId())
                                .modeNameEN(m.getModeNameEN())
                                .modeNameTH(m.getModeNameTH())
                                .build();
        }

        public static ProjectSupportFundJpa mapToJpa(ProjectJpa project, ProjectSupportFundRequest request) {
                ProjectSupportFundJpa supportFund = ProjectSupportFundJpa.create(
                                project,
                                request.getTotalSupportAmount(),
                                request.getMaxApprovedProjects(),
                                request.getMaxSupportPerProject(),
                                null); // Initialize with null, will set disbursement schedules after creation
                return supportFund;
        }

        public static ProjectSupportFundResponse mapToResponse(ProjectSupportFundJpa supportFund) {
                return new ProjectSupportFundResponse(
                                supportFund.getId(),
                                supportFund.getTotalSupportAmount(),
                                supportFund.getMaxApprovedProjects(),
                                supportFund.getMaxSupportPerProject(),
                                supportFund.getCreatedAt(),
                                supportFund.getUpdatedAt(),
                                supportFund.getDisbursementSchedules() != null
                                                ? supportFund.getDisbursementSchedules().stream()
                                                                .map(ProjectMapper::mapToResponse)
                                                                .collect(Collectors.toList())
                                                : Collections.emptyList());
        }

        public static DisbursementScheduleJpa toJpa(DisbursementScheduleRequest request, FileUploadJobJpa exampleFile) {
                log.info("Mapping DisbursementScheduleRequest to Domain - installmentNo: {}, percent: {}, maxAmount: {}",
                                request.getInstallmentNo(), request.getPercent(), request.getMaxAmount());

                DisbursementScheduleJpa result = DisbursementScheduleJpa.create(
                                null, // projectSupportFund will be set by caller
                                request.getInstallmentNo(),
                                request.getPercent(),
                                request.getMaxAmount(),
                                request.getExampleFileName(),
                                exampleFile);

                log.info("Created DisbursementSchedule domain - installmentNo: {}", result.getInstallmentNo());
                return result;
        }

        public static void applyToExisting(DisbursementScheduleJpa existing, DisbursementScheduleRequest request,
                        FileUploadJobJpa exampleFile) {
                if (existing == null)
                        return;
                existing.setInstallmentNo(request.getInstallmentNo());
                existing.setPercent(request.getPercent());
                existing.setMaxAmount(request.getMaxAmount());
                existing.setExampleFile(exampleFile);
                existing.setExampleFileName(request.getExampleFileName());
        }

        public static DisbursementScheduleResponse mapToResponse(DisbursementScheduleJpa disbursementSchedule) {
                return new DisbursementScheduleResponse(
                                disbursementSchedule.getId(),
                                disbursementSchedule.getInstallmentNo(),
                                disbursementSchedule.getPercent(),
                                disbursementSchedule.getMaxAmount(),
                                disbursementSchedule.getDueDate(),
                                disbursementSchedule.getExampleFile(),
                                disbursementSchedule.getExampleFileName());
        }

        /**
         * Map ProjectJpa to ContractListResponse สำหรับ Contract List
         * ดึงข้อมูลจาก ProjectJpa โดยตรง
         * @param project ProjectJpa entity
         * @param rowNumber ลำดับที่ auto-generated
         * @return ContractListResponse
         */
        public static ContractListResponse mapToContractListResponse(ProjectJpa project, Long rowNumber) {
                if (project == null)
                        return null;
                return ContractListResponse.builder()
                                .rowNumber(rowNumber)
                                .projectId(project.getId())
                                .projectCode(project.getProjectCode())
                                .projectFullName(project.getProjectFullName())
                                .updatedAt(project.getUpdatedAt())
                                .contractStatus(project.getContractStatus() != null
                                                ? new Language(project.getContractStatus().toString(),
                                                                project.getContractStatus().getDescription())
                                                : null)
                                .build();
        }

}
