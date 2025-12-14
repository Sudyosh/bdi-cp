package th.or.bdi.fund.service.approvalletter;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.NotificationResultStatus;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.GrantApplicationScoreRepository;
import th.or.bdi.fund.repository.ProjectRepository;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.EsarabunRequest;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.ProjectApprovalResultSearchRequest;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.ProjectCandidatesResponse;
import th.or.bdi.fund.service.approvalletter.mapper.ProjectApproveResultMapper;
import th.or.bdi.fund.service.grantapplication.ApplicationManagementService;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;
import th.or.bdi.fund.service.project.mapper.ProjectMapper;

@Service
@RequiredArgsConstructor
public class ApprovalLetterService {
        private final ProjectRepository projectRepo;
        private final ProjectApprovalSpec projectApprovalSpec;
        private final GrantApplicationRepository grantApplicationRepo;
        private final GrantApplicationScoreRepository grantApplicationScoreRepo;
        private final ApplicationManagementService applicationManagementService;
        private final FileUploadJobRepository fileUploadJobRepository;

        public Page<ProjectResponse> getProjectApprovalResult(ProjectApprovalResultSearchRequest request,
                        Pageable pageable) {
                Specification<ProjectJpa> spec = projectApprovalSpec.searchProject(request);
                Page<ProjectJpa> projects = projectRepo.findAll(spec, pageable);
                return projects.map(ProjectMapper::mapToResponse);
        }

        public List<StatusCountResponse> getProjectApprovalResultStatusCounts() {
                Specification<ProjectJpa> spec = projectApprovalSpec
                                .countByNotificationResultStatus(NotificationResultStatus.WAIT_FOR_ESARABUN);
                long waitingForEsarabunCount = projectRepo.count(spec);
                spec = projectApprovalSpec.countByNotificationResultStatus(NotificationResultStatus.WAIT_FOR_SIGNOFF);
                long waitingForSignoffCount = projectRepo.count(spec);
                spec = projectApprovalSpec.countByNotificationResultStatus(NotificationResultStatus.SIGNOFF_COMPLETED);
                long signoffCompletedCount = projectRepo.count(spec);
                spec = projectApprovalSpec.countByNotificationResultStatus(NotificationResultStatus.CANCELLED);
                long cancelledCount = projectRepo.count(spec);

                long totalCount = waitingForEsarabunCount + waitingForSignoffCount + signoffCompletedCount
                                + cancelledCount;

                return List.of(
                                StatusCountResponse.builder()
                                                .label("ทั้งหมด")
                                                .value("ALL")
                                                .count(totalCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(NotificationResultStatus.WAIT_FOR_ESARABUN.getDescription())
                                                .value(NotificationResultStatus.WAIT_FOR_ESARABUN.name())
                                                .count(waitingForEsarabunCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(NotificationResultStatus.WAIT_FOR_SIGNOFF.getDescription())
                                                .value(NotificationResultStatus.WAIT_FOR_SIGNOFF.name())
                                                .count(waitingForSignoffCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(NotificationResultStatus.SIGNOFF_COMPLETED.getDescription())
                                                .value(NotificationResultStatus.SIGNOFF_COMPLETED.name())
                                                .count(signoffCompletedCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(NotificationResultStatus.CANCELLED.getDescription())
                                                .value(NotificationResultStatus.CANCELLED.name())
                                                .count(cancelledCount)
                                                .build());

        }

        public List<ProjectCandidatesResponse> getCandidatesByProject(Integer projectId) {
                ProjectJpa project = projectRepo.findById(projectId)
                                .orElseThrow(() -> new BaseNotFoundException("error.project.notfound", projectId));

                Integer numberOfCandidates = project.getProjectSupportFund().getMaxApprovedProjects();

                // ดึง grant application IDs ที่มีคะแนนรวมสูงสุด (เรียงลำดับแล้ว)
                List<Object[]> topNResults = grantApplicationScoreRepo
                                .findTopNGrantApplicationIdsByTotalScore(projectId, numberOfCandidates);

                // แปลง Object[] เป็น List<Long> (grant application IDs)
                List<Long> topNGrantApplicationIds = topNResults.stream()
                                .map(result -> ((Number) result[0]).longValue())
                                .collect(Collectors.toList());

                // ดึง grant applications ตาม IDs ที่ได้
                List<GrantApplicationJpa> grantApplications = grantApplicationRepo.findAllById(topNGrantApplicationIds);

                // แปลงเป็น response
                return grantApplications.stream()
                                .map(grantApplication -> {
                                        Language projectGrantName = applicationManagementService
                                                        .getProjectGrantName(grantApplication);
                                        long totalScore = topNResults.stream()
                                                        .filter(result -> ((Number) result[0])
                                                                        .longValue() == grantApplication.getId())
                                                        .mapToLong(result -> ((Number) result[1]).longValue())
                                                        .sum();
                                        return ProjectApproveResultMapper.mapToProjectCandidatesResponse(
                                                        grantApplication, projectGrantName,
                                                        totalScore);
                                })
                                .collect(Collectors.toList());
        }

        public void updateEsarabuns(EsarabunRequest request) {
                GrantApplicationJpa grantApplication = grantApplicationRepo
                                .findById(request.getGrantApplicationId())
                                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound",
                                                request.getGrantApplicationId()));

                if (!grantApplication.isStatusDocumentCompleted()) {
                        throw new BaseBadRequestException("error.application.is_not_status_completed");
                }

                FileUploadJobJpa file = fileUploadJobRepository.findById(request.getApprovalDocumentFileId())
                                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound",
                                                request.getApprovalDocumentFileId()));

                file.markAsUsed();

                grantApplication.setESarabun(request.getESarabun());
                grantApplication.setESarabunDate(request.getESarabunDate());
                grantApplication.setApprovalDocument(file);

                grantApplication.changeSubmitDocumentStatusToSubmitDocumentPendingDocument();

                grantApplicationRepo.save(grantApplication);
        }

        public void confirmSignOffSuccess(Integer projectId) {
                ProjectJpa project = projectRepo.findById(projectId)
                                .orElseThrow(() -> new BaseNotFoundException("error.project.notfound", projectId));

                List<GrantApplicationJpa> grants = grantApplicationRepo
                                .findByProjectIdAndApprovalDocumentNotNullAndConfirmWithdrawal(projectId);

                grants.forEach(GrantApplicationJpa::markAsConfirmApproveDocument);

                project.changeNotificationResultStatusToSignoffCompleted();

                projectRepo.save(project);
        }

}
