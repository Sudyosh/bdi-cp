package th.or.bdi.fund.service.grantapplication;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.service.ApplicationCodeGeneratorService;
import th.or.bdi.fund.domain.valueobject.ApplicationGroupStatus;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ApplicationStep;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.EntityType;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.WithdrawalStatus;
import th.or.bdi.fund.entity.ApplicationDocumentJpa;
import th.or.bdi.fund.entity.ApplicationFormAnswersJpa;
import th.or.bdi.fund.entity.ApplicationStepTrackingJpa;
import th.or.bdi.fund.entity.BDIAccBusinessTypeJpa;
import th.or.bdi.fund.entity.BDIAccCompanyJpa;
import th.or.bdi.fund.entity.BDIAccIndustryTypeJpa;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantApplicationScoreJpa;
import th.or.bdi.fund.entity.GrantWithdrawalJpa;
import th.or.bdi.fund.entity.ProjectDynamicFieldJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.entity.ScoringCriteriaItemJpa;
import th.or.bdi.fund.entity.VotingAgendaItemJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseInternalServerErrorException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.ApplicationDocumentRepository;
import th.or.bdi.fund.repository.ApplicationFormAnswersRepository;
import th.or.bdi.fund.repository.ApplicationStepTrackingRepository;
import th.or.bdi.fund.repository.BDIAccCompanyMemberRepository;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.GrantApplicationScoreRepository;
import th.or.bdi.fund.repository.GrantWithdrawalRepository;
import th.or.bdi.fund.repository.ProjectDynamicFieldRepository;
import th.or.bdi.fund.repository.ProjectRepository;
import th.or.bdi.fund.repository.ScoringCriteriaItemRepository;
import th.or.bdi.fund.repository.UserRepository;
import th.or.bdi.fund.repository.VotingAgendaItemRepository;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.grantapplication.dto.ApplicationStepTracking.StepReviewRequest;
import th.or.bdi.fund.service.grantapplication.dto.ApplicationStepTracking.StepTrackingResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationDocumentResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationSearchRequest;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationStepResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.DocumentRequest;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.DynamicFieldAnswerRequest;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationCountByStatusResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationRequest;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationScoreResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationStep2Request;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.RegisterInfomationResponse;
import th.or.bdi.fund.service.grantapplication.dto.WithdrawalDto.WithdrawalRequest;
import th.or.bdi.fund.service.grantapplication.dto.WithdrawalDto.WithdrawalResponse;
import th.or.bdi.fund.service.grantapplication.mapper.ApplicationDocumentMapper;
import th.or.bdi.fund.service.grantapplication.mapper.ApplicationStepTrackingMapper;
import th.or.bdi.fund.service.grantapplication.mapper.GrantApplicationMapper;
import th.or.bdi.fund.service.grantapplication.mapper.WithdrawalMapper;
import th.or.bdi.fund.service.project.ProjectManagementService;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.GivenScoreResponse;
import th.or.bdi.fund.service.votingagenda.mapper.ScoringCriteriaItemMapper;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationManagementService {

        private final GrantApplicationRepository applicationRepository;
        private final ProjectRepository projectRepository;
        private final ProjectDynamicFieldRepository dynamicFieldRepository;
        private final ApplicationFormAnswersRepository dynamicFieldAnswerRepository;
        private final UserRepository userRepository;
        private final ApplicationStepTrackingRepository stepTrackingRepository;
        private final FileUploadJobRepository fileUploadJobRepository;
        private final ApplicationDocumentRepository applicationDocumentRepository;
        private final CurrentUserService currentUserService;
        private final ApplicationCodeGeneratorService applicationCodeGeneratorService;
        private final GrantWithdrawalRepository grantWithdrawalRepository;
        private final VotingAgendaItemRepository votingAgendaItemRepository;
        private final BDIAccCompanyMemberRepository BDIAccCompanyMemberRepository;
        private final ScoringCriteriaItemRepository scoringCriteriaItemRepository;
        private final GrantApplicationScoreRepository grantApplicationScoreRepository;
        private final ProjectManagementService projectManagementService;

        public ApplicationStepResponse create(GrantApplicationRequest request) {

                Long userId = currentUserService.getCurrentUserId();

                // Create new grant application
                BDIUserJpa user = userRepository.findById(userId)
                                .orElseThrow(() -> new BaseNotFoundException("error.user.notfound", userId));

                BDIAccCompanyJpa company = getCompanyForLegalEntityMode(request, userId);

                // Check if project exists
                ProjectJpa project = projectRepository.findById(request.getProjectId())
                                .orElseThrow(() -> new BaseNotFoundException("error.project.notfound",
                                                request.getProjectId()));

                if (isExistingApplication(request, userId, project) && request.getGrantApplicationId() == null) {
                        throw new BaseNotFoundException("error.application.already_exists", request.getProjectId());
                }

                if (request.getGrantApplicationId() != null) { // แก้ไขฟอร์ม
                        return update(request.getGrantApplicationId(), request);
                } else {
                        validateBeforeSubmit(request);

                        String applicationCode = request.isSubmitImmediately() ? applicationCodeGeneratorService
                                        .generateApplicationCode(project.getProjectCode()) : null;

                        ApplicationStatus.Status applicationStatus = request.isSubmitImmediately()
                                        ? ApplicationStatus.Status.PENDING_REVIEW
                                        : ApplicationStatus.Status.DRAFT;

                        GrantApplicationJpa grantApplication = GrantApplicationJpa.builder()
                                        .applicationCode(applicationCode)
                                        .project(project)
                                        .user(user)
                                        .company(company)
                                        .registrationMode(request.getRegistrationMode().name())
                                        .applicationStatus(applicationStatus)
                                        .registeredAt(LocalDateTime.now())
                                        .updatedAt(LocalDateTime.now())
                                        .build();

                        GrantApplicationJpa newApplicant = applicationRepository.save(grantApplication);

                        // Save dynamic field answers if provided
                        // Step 1
                        saveDynamicFieldAnswers(newApplicant, request.getStep1().getDynamicFieldAnswers());

                        // Step 2
                        if (request.getStep2() != null) {
                                saveBusinessType(newApplicant, request.getStep2());

                        }

                        // Step 3
                        if (request.getStep3() != null) {
                                saveDescription(newApplicant, request.getStep3().getProjectDescription());

                                saveProjectPresentDocument(newApplicant,
                                                request.getStep3().getProjectPresentFileId());
                        }

                        // Step 1
                        trackStepSubmission(newApplicant, ApplicationStep.DYNAMIC_FIELDS,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);
                        // Step 2
                        trackStepSubmission(newApplicant, ApplicationStep.BUSINESS_TYPE,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);

                        // Step 3.1
                        trackStepSubmission(newApplicant, ApplicationStep.DESCRIPTION,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);

                        // Step 3.2
                        trackStepSubmission(newApplicant, ApplicationStep.DOCUMENTS,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);

                        if (request.isSubmitImmediately()) {
                                newApplicant.submitRegister();
                        }

                        return mapToResponse(newApplicant);
                }

        }

        private BDIAccCompanyJpa getCompanyForLegalEntityMode(GrantApplicationRequest request, Long userId) {
                BDIAccCompanyJpa company = null;
                if (request.getRegistrationMode() == EntityType.LEGAL_ENTITY) {
                        if (request.getCompanyId() == null) {
                                throw new BaseBadRequestException("error.company.not_null");
                        }
                        var companyMember = BDIAccCompanyMemberRepository.findByUserIdAndCompany_Id(userId,
                                        request.getCompanyId());
                        if (companyMember == null) {
                                throw new BaseNotFoundException("error.user.company.notfound");
                        }
                        company = companyMember.getCompany();
                }
                return company;
        }

        private void validateBeforeSubmit(GrantApplicationRequest request) {
                if (request.isSubmitImmediately() == true) { // ส่งจริง
                        if (request.getStep1() == null || request.getStep1().getDynamicFieldAnswers().isEmpty()) {
                                throw new BaseBadRequestException("error.application.step1.required");
                        }
                        if (request.getStep2().getBusinessTypeIds().isEmpty()
                                        || request.getStep2().getSubBusinessTypeIds().isEmpty() ||
                                        request.getStep2().getTechSector() == null) {
                                throw new BaseBadRequestException("error.application.step2.required");
                        }
                        if (request.getStep3() == null || request.getStep3().getProjectDescription().isEmpty() ||
                                        request.getStep3().getProjectPresentFileId() == null) {
                                throw new BaseBadRequestException("error.application.step3.required");
                        }
                }
        }

        public ApplicationStepResponse update(Long grantApplicationId, GrantApplicationRequest request) {
                Long userId = currentUserService.getCurrentUserId();

                GrantApplicationJpa grantApplication = getGrantApplicationByIdAndUser(grantApplicationId, userId);

                if (isSubmitAndNoHaveApplicationCode(request.isSubmitImmediately(), grantApplication)) {
                        grantApplication.setApplicationCode(
                                        applicationCodeGeneratorService
                                                        .generateApplicationCode(grantApplication.getProject()
                                                                        .getProjectCode()));
                }

                // Only allow updates if status is DRAFT or RETURNED_FOR_REVISION
                if (!grantApplication.isAvailableToEdit()) {
                        throw new BaseBadRequestException("error.application.update_submitted");
                }

                // Update dynamic field answers
                if (request.getStep1() != null && request.getStep1().getDynamicFieldAnswers() != null) {
                        ApplicationStepTrackingJpa step1 = stepTrackingRepository
                                        .findByGrantApplicationAndStep(grantApplication, ApplicationStep.DYNAMIC_FIELDS)
                                        .orElseThrow(() -> new BaseInternalServerErrorException(
                                                        "error.appcalition.step.invalid"));
                        if (step1.getRevisionDueDate() != null
                                        && step1.getRevisionDueDate().isBefore(LocalDateTime.now())) {
                                throw new BaseBadRequestException("error.application.revise.overdue");
                        }
                        // Save new answers
                        saveDynamicFieldAnswers(grantApplication, request.getStep1().getDynamicFieldAnswers());
                        // Track step 1 update
                        trackStepSubmission(grantApplication, ApplicationStep.DYNAMIC_FIELDS,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);
                }

                // Track step 2 update if provided

                if (request.getStep2() != null) {
                        ApplicationStepTrackingJpa step2 = stepTrackingRepository
                                        .findByGrantApplicationAndStep(grantApplication, ApplicationStep.BUSINESS_TYPE)
                                        .orElseThrow(() -> new BaseInternalServerErrorException(
                                                        "error.appcalition.step.invalid"));
                        if (step2.getRevisionDueDate() != null
                                        && step2.getRevisionDueDate().isBefore(LocalDateTime.now())) {
                                throw new BaseBadRequestException("error.application.revise.overdue");
                        }
                        saveBusinessType(grantApplication, request.getStep2());
                        trackStepSubmission(grantApplication, ApplicationStep.BUSINESS_TYPE,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);
                }

                // Track step 3 update if provided
                if (request.getStep3() != null) {

                        // 3.1 description
                        if (request.getStep3().getProjectDescription() != null) {
                                ApplicationStepTrackingJpa step31 = stepTrackingRepository
                                                .findByGrantApplicationAndStep(grantApplication,
                                                                ApplicationStep.DESCRIPTION)
                                                .orElseThrow(() -> new BaseInternalServerErrorException(
                                                                "error.appcalition.step.invalid"));
                                if (step31.getRevisionDueDate() != null
                                                && step31.getRevisionDueDate().isBefore(LocalDateTime.now())) {
                                        throw new BaseBadRequestException("error.application.revise.overdue");
                                }
                                grantApplication.setProjectDescription(request.getStep3().getProjectDescription());
                        }

                        // 3.2 present document
                        if (request.getStep3().getProjectPresentFileId() != null) {
                                ApplicationStepTrackingJpa step32 = stepTrackingRepository
                                                .findByGrantApplicationAndStep(grantApplication,
                                                                ApplicationStep.DOCUMENTS)
                                                .orElseThrow(() -> new BaseInternalServerErrorException(
                                                                "error.appcalition.step.invalid"));
                                if (step32.getRevisionDueDate() != null
                                                && step32.getRevisionDueDate().isBefore(LocalDateTime.now())) {
                                        throw new BaseBadRequestException("error.application.revise.overdue");
                                }
                                saveProjectPresentDocument(grantApplication,
                                                request.getStep3().getProjectPresentFileId());
                        }

                        trackStepSubmission(grantApplication, ApplicationStep.DESCRIPTION,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);
                        trackStepSubmission(grantApplication, ApplicationStep.DOCUMENTS,
                                        request.isSubmitImmediately() ? DocumentStatus.PENDING_REVIEW
                                                        : DocumentStatus.DRAFT);
                }

                if (request.isSubmitImmediately()) {
                        grantApplication.submitRegister();
                }

                GrantApplicationJpa savedGrantApplication = applicationRepository.save(grantApplication);

                return mapToResponse(savedGrantApplication);
        }

        public Page<ApplicationStepResponse> search(ApplicationSearchRequest request, Pageable pageable) {
                Long userId = currentUserService.getCurrentUserId();
                Page<GrantApplicationJpa> grantApplications = applicationRepository
                                .findGrantTrackingRegisteredByUserIdAndFilters(
                                                userId, request.getProjectId(), request.getStatus(), pageable);
                return grantApplications.map(this::mapToResponse);
        }

        public ApplicationStepResponse get(Long grantApplicationId) {
                Long userId = currentUserService.getCurrentUserId();
                GrantApplicationJpa grantApplication = getGrantApplicationByIdAndUser(grantApplicationId, userId);
                return mapToResponse(grantApplication);
        }

        public List<StepTrackingResponse> getApplicationRevision(Long grantApplicationId) {
                GrantApplicationJpa grantApplication = applicationRepository.findById(grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.application.notfound",
                                                grantApplicationId));

                List<ApplicationStepTrackingJpa> statusRevision = grantApplication.getApplicationStepTrackings()
                                .stream()
                                .filter(s -> s.getStatus() == DocumentStatus.RETURNED_FOR_REVISION ||
                                                s.getStatus() == DocumentStatus.INCONSISTENT_ATTRIBUTES)
                                .toList();

                return statusRevision.stream()
                                .sorted(Comparator.comparing(ApplicationStepTrackingJpa::getId))
                                .map(ApplicationStepTrackingMapper::mapToStepTrackingResponse).toList();
        }

        public GrantApplicationScoreResponse getMyScore(Long grantApplicationId) {
                Long userId = currentUserService.getCurrentUserId();

                GrantApplicationJpa grant = getGrantApplicationByIdAndUser(grantApplicationId, userId);

                Optional<VotingAgendaItemJpa> agenda = votingAgendaItemRepository
                                .findFinalVoteByProjectId(grant.getProject().getId());
                List<GivenScoreResponse> givenScores = new ArrayList<>();
                if (agenda.isPresent()) {
                        List<ScoringCriteriaItemJpa> scoreCriterias = scoringCriteriaItemRepository
                                        .findParentItemsByAgendaId(agenda.get().getId());
                        givenScores = scoreCriterias.stream().map((s) -> {
                                GrantApplicationScoreJpa grantScore = grantApplicationScoreRepository
                                                .findByGrantApplicationIdAndScoringCriteriaItemId(grantApplicationId,
                                                                s.getId())
                                                .orElse(null);
                                Double givenScore = grantScore != null ? grantScore.getScore() : null;

                                return ScoringCriteriaItemMapper.mapToResponse(s, givenScore);
                        }).toList();

                }

                Language projectGrantName = this.getProjectGrantName(grant);

                GrantApplicationScoreResponse response = GrantApplicationScoreResponse.builder()
                                .grantApplication(GrantApplicationMapper.mapToResponse(grant, projectGrantName))
                                .scores(givenScores)
                                .build();

                return response;
        }

        /**
         * ตรวจสอบสถานะ step ของ application
         */
        public List<StepTrackingResponse> getStepTracking(Long grantApplicationId) {
                GrantApplicationJpa grantApplication = applicationRepository.findById(grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.application.notfound",
                                                grantApplicationId));
                return grantApplication.getApplicationStepTrackings().stream()
                                .sorted(Comparator.comparing(ApplicationStepTrackingJpa::getId))
                                .map(ApplicationStepTrackingMapper::mapToStepTrackingResponse).toList();
        }

        public Object getStepTrackingDetail(Long grantApplicationId, Long stepId) {
                ApplicationStepTrackingJpa stepTracking = stepTrackingRepository
                                .findByIdAndGrantApplicationId(stepId, grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.step_tracking.notfound_by_id_and_application_id", stepId,
                                                grantApplicationId));

                if (stepTracking.getStep() == ApplicationStep.DYNAMIC_FIELDS) {
                        return GrantApplicationMapper.mapToStep1Response(stepTracking.getGrantApplication());
                } else if (stepTracking.getStep() == ApplicationStep.BUSINESS_TYPE) {
                        return GrantApplicationMapper.mapToStep2Response(stepTracking.getGrantApplication());
                } else if (stepTracking.getStep() == ApplicationStep.DESCRIPTION) {
                        List<ApplicationDocumentResponse> documents = applicationDocumentRepository
                                        .findByGrantApplication_Id(stepTracking.getGrantApplication().getId())
                                        .stream()
                                        .map(ApplicationDocumentMapper::mapToResponse)
                                        .toList();

                        return GrantApplicationMapper.mapToStep3Response(stepTracking.getGrantApplication(), documents);
                } else if (stepTracking.getStep() == ApplicationStep.DOCUMENTS) {
                        List<ApplicationDocumentResponse> documents = applicationDocumentRepository
                                        .findByGrantApplication_Id(stepTracking.getGrantApplication().getId())
                                        .stream()
                                        .map(ApplicationDocumentMapper::mapToResponse)
                                        .toList();

                        return GrantApplicationMapper.mapToStep3Response(stepTracking.getGrantApplication(), documents);
                }

                return null;
        }

        /**
         * อัพเดทสถานะการตรวจสอบ step (สำหรับ admin/reviewer)
         */
        public void updateStepReviewStatus(Long grantApplicationId, StepReviewRequest request) {
                Long reviewerId = currentUserService.getCurrentUserId();

                ApplicationStepTrackingJpa stepTracking = stepTrackingRepository
                                .findByIdAndGrantApplicationId(request.getStepTrackingId(), grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException("error.step_tracking.notfound",
                                                request.getStepTrackingId(), grantApplicationId));

                BDIUserJpa reviewer = userRepository.findById(reviewerId)
                                .orElseThrow(() -> new BaseNotFoundException("error.user.notfound", reviewerId));

                stepTracking.setStatus(request.getStatus());
                stepTracking.setReviewedAt(LocalDateTime.now());
                stepTracking.setReviewerComment(request.getComment());
                stepTracking.setReviewedBy(reviewer);
                stepTracking.setRevisionDueDate(request.getRevisionDueDate());
                stepTracking.setUpdatedAt(LocalDateTime.now());

                stepTracking.getGrantApplication().updateApplicationStatus();

                stepTrackingRepository.save(stepTracking);
        }

        public void deleteApplication(Long applicationId, Long deletedBy) {
                GrantApplicationJpa grantApplication = applicationRepository.findById(applicationId)
                                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound",
                                                applicationId));

                grantApplication.markAsDeleted(deletedBy);
                applicationRepository.save(grantApplication);
        }

        public Page<WithdrawalResponse> getWithdrawal(Long grantApplicationId, Pageable pageable) {
                Page<GrantWithdrawalJpa> withdrawals = grantWithdrawalRepository
                                .findByGrantApplicationId(grantApplicationId, pageable);
                return withdrawals.map(WithdrawalMapper::mapToResponse);
        }

        public void withdrawalApplication(Long grantApplicationId, WithdrawalRequest request) {
                Long userId = currentUserService.getCurrentUserId();
                GrantApplicationJpa grantApplication = getGrantApplicationByIdAndUser(grantApplicationId, userId);

                boolean shouldUpdateContractStatus = false;
                if (grantApplication.isStageRegister()) {
                        grantApplication.setApplicationStatusAndUpdate(ApplicationStatus.Status.WITHDRAWN);
                } else if (grantApplication.isStageSubmitDocument()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_WITHDRAWN);
                        shouldUpdateContractStatus = true;
                } else if (grantApplication.isStageContract()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.CONTRACT_WITHDRAWN);
                        shouldUpdateContractStatus = true;
                }

                GrantWithdrawalJpa withdrawal = GrantWithdrawalJpa.builder()
                                .grantApplication(grantApplication)
                                .reason(request.getReason())
                                .status(WithdrawalStatus.PENDING_REVIEW)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();
                grantWithdrawalRepository.save(withdrawal);

                // อัพเดท ContractStatus ของโครงการ
                if (shouldUpdateContractStatus && grantApplication.getProject() != null) {
                        projectManagementService.updateContractStatus(grantApplication.getProject().getId());
                }
        }

        public void approveWithdrawal(Long grantApplicationId, Long withdrawalId) {
                Long userId = currentUserService.getCurrentUserId();
                BDIUserJpa user = userRepository.findById(userId)
                                .orElseThrow(() -> new BaseNotFoundException("error.user.notfound", userId));

                GrantWithdrawalJpa withdrawal = grantWithdrawalRepository
                                .findByIdAndGrantApplicationId(withdrawalId, grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException("error.withdrawal.notfound",
                                                withdrawalId, grantApplicationId));
                GrantApplicationJpa grantApplication = withdrawal.getGrantApplication();
                boolean shouldUpdateContractStatus = false;
                if (grantApplication.isStageRegister()) {
                        grantApplication.setApplicationStatusAndUpdate(ApplicationStatus.Status.CONFIRM_WITHDRAWAL);
                } else if (grantApplication.isStageSubmitDocument()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL);
                        shouldUpdateContractStatus = true;
                } else if (grantApplication.isStageContract()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.CONTRACT_CONFIRM_WITHDRAWAL);
                        shouldUpdateContractStatus = true;
                }
                grantApplication.setUpdatedAt(LocalDateTime.now());

                withdrawal.setGrantApplication(grantApplication);
                withdrawal.setApprovedBy(user);
                withdrawal.setApprovedAt(LocalDateTime.now());
                withdrawal.setStatus(WithdrawalStatus.CONFIRM_WITHDRAWAL);
                withdrawal.setUpdatedAt(LocalDateTime.now());
                grantWithdrawalRepository.save(withdrawal);

                // อัพเดท ContractStatus ของโครงการ
                if (shouldUpdateContractStatus && grantApplication.getProject() != null) {
                        projectManagementService.updateContractStatus(grantApplication.getProject().getId());
                }
        }

        public void cancelWithdrawal(Long grantApplicationId) {
                GrantWithdrawalJpa lastWithdrawal = grantWithdrawalRepository
                                .findLastWithdrawalByGrantApplicationId(grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.withdrawal.notfound_by_application_id",
                                                grantApplicationId));

                if (lastWithdrawal.getStatus() == WithdrawalStatus.CONFIRM_WITHDRAWAL) {
                        throw new BaseBadRequestException("error.withdrawal.not_cancellable");
                }

                GrantApplicationJpa grantApplication = lastWithdrawal.getGrantApplication();
                boolean shouldUpdateContractStatus = false;
                if (grantApplication.isStageRegister()) {
                        grantApplication.updateApplicationStatus();
                } else if (grantApplication.isStageSubmitDocument()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_DOCUMENT);
                        shouldUpdateContractStatus = true;
                } else if (grantApplication.isStageContract()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.CONTRACT_PENDING_REVIEW);
                        shouldUpdateContractStatus = true;
                }

                grantWithdrawalRepository.save(lastWithdrawal);

                // อัพเดท ContractStatus ของโครงการ
                if (shouldUpdateContractStatus && grantApplication.getProject() != null) {
                        projectManagementService.updateContractStatus(grantApplication.getProject().getId());
                }
        }

        public void delete(Long grantApplicationId) {
                Long userId = currentUserService.getCurrentUserId();

                GrantApplicationJpa grantApplication = getGrantApplicationByIdAndUser(grantApplicationId, userId);

                // Only allow deletion if status is DRAFT
                if (grantApplication.getApplicationStatus() != ApplicationStatus.Status.DRAFT) {
                        throw new RuntimeException("Cannot delete submitted application");
                }

                applicationRepository.delete(grantApplication);
        }

        public Language getProjectGrantName(GrantApplicationJpa grantApplication) {
                String thaiName = "";
                String englishName = "";

                String formSection = grantApplication.getRegistrationMode();

                Optional<ApplicationFormAnswersJpa> thai = dynamicFieldAnswerRepository
                                .findGrantApplicationThaiNameByGrantApplicationId(grantApplication.getId(),
                                                formSection);
                Optional<ApplicationFormAnswersJpa> english = dynamicFieldAnswerRepository
                                .findGrantApplicationEnglishNameByGrantApplicationId(grantApplication.getId(),
                                                formSection);
                if (thai.isPresent()) {
                        thaiName = thai.get().getAnswerText();
                }
                if (english.isPresent()) {
                        englishName = english.get().getAnswerText();
                }
                return new Language(englishName, thaiName);
        }

        public List<GrantApplicationCountByStatusResponse> getApplicationCountsByStatus(Long userId) {

                int registeredCount = applicationRepository.countRegistered(userId);
                int registeredPendingCount = applicationRepository
                                .countByStatusActionRequiredAndSubmitDocumentStatusIsNull(userId);

                int fundedAndDocumentVerifyCount = applicationRepository.countFundedAndDocumentVerify(userId);
                int fundedAndDocumentVerifyPendingCount = applicationRepository
                                .countFundedAndDocumentVerifyStatusReturnForRevision(userId);

                List<GrantApplicationCountByStatusResponse> countByStatus = new ArrayList<>();
                countByStatus.add(GrantApplicationCountByStatusResponse.builder()
                                .status(new Language(ApplicationGroupStatus.REGISTERED.name(),
                                                ApplicationGroupStatus.REGISTERED.getDescription()))
                                .projects(registeredCount)
                                .pendingProjects(registeredPendingCount)
                                .build());
                countByStatus.add(GrantApplicationCountByStatusResponse.builder()
                                .status(new Language(ApplicationGroupStatus.FUNDED_AND_DOCUMENT_VERIFY.name(),
                                                ApplicationGroupStatus.FUNDED_AND_DOCUMENT_VERIFY.getDescription()))
                                .projects(fundedAndDocumentVerifyCount)
                                .pendingProjects(fundedAndDocumentVerifyPendingCount)
                                .build());
                countByStatus.add(GrantApplicationCountByStatusResponse.builder()
                                .status(new Language(ApplicationGroupStatus.CONTRACT.name(),
                                                ApplicationGroupStatus.CONTRACT.getDescription()))
                                .projects(0)
                                .pendingProjects(0)
                                .build());
                countByStatus.add(GrantApplicationCountByStatusResponse.builder()
                                .status(new Language(ApplicationGroupStatus.DISBURSEMENT.name(),
                                                ApplicationGroupStatus.DISBURSEMENT.getDescription()))
                                .projects(0)
                                .pendingProjects(0)
                                .build());
                return countByStatus;
        }

        public GrantApplicationResponse getApplicationsByProject(Integer projectId, Long userId) {
                Optional<GrantApplicationJpa> grantApplication = applicationRepository.findByProject_IdAndUserId(
                                projectId,
                                userId);
                if (grantApplication.isPresent()) {
                        return GrantApplicationMapper.mapToResponse(grantApplication.get(), new Language(null, null));
                }
                return null;
        }

        public RegisterInfomationResponse getRegisterInfomation(Long grantApplicationId) {
                GrantApplicationJpa grantApplication = applicationRepository.findById(grantApplicationId)
                                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound",
                                                grantApplicationId));
                Language registrationMode = new Language(
                                EntityType.valueOf(grantApplication.getRegistrationMode()).name(),
                                EntityType.valueOf(grantApplication.getRegistrationMode()).getDescription());

                BDIUserJpa user = null;
                BDIAccCompanyJpa company = null;

                boolean isIndivitual = grantApplication.getRegistrationMode().equals(EntityType.INDIVIDUAL.name());
                if (isIndivitual) {
                        user = grantApplication.getUser();
                } else {
                        company = grantApplication.getCompany();
                }

                return GrantApplicationMapper.mapToResponse(grantApplication, registrationMode, company, user);

        }

        private boolean isSubmitAndNoHaveApplicationCode(boolean isSubmitImmediately,
                        GrantApplicationJpa grantApplication) {
                return grantApplication.getApplicationCode() == null && isSubmitImmediately;
        }

        private void saveDynamicFieldAnswers(GrantApplicationJpa application,
                        List<DynamicFieldAnswerRequest> answers) {
                for (DynamicFieldAnswerRequest answerRequest : answers) {
                        // เช็คว่าเคยมีคำตอบอยู่แล้วหรือไม่
                        Optional<ApplicationFormAnswersJpa> existingAnswer = dynamicFieldAnswerRepository
                                        .findByFieldIdAndGrantApplicationId(answerRequest.getFieldId(),
                                                        application.getId());
                        if (existingAnswer.isPresent()) {
                                existingAnswer.get().setAnswerText(answerRequest.getAnswerText());
                                dynamicFieldAnswerRepository.save(existingAnswer.get());
                                continue;
                        } else {
                                ProjectDynamicFieldJpa field = dynamicFieldRepository
                                                .findById(answerRequest.getFieldId())
                                                .orElseThrow(
                                                                () -> new BaseNotFoundException(
                                                                                "error.dynamic_form.notfound",
                                                                                answerRequest.getFieldId()));

                                if (field.getProject().getId() != application.getProject().getId()) {
                                        throw new BaseBadRequestException("error.dynamic_form.project_not_match");
                                }

                                ApplicationFormAnswersJpa answer = new ApplicationFormAnswersJpa();
                                application.getApplicationFormAnswers().add(answer);
                                answer.setGrantApplication(application);
                                answer.setField(field);
                                answer.setAnswerText(answerRequest.getAnswerText());

                                dynamicFieldAnswerRepository.save(answer);
                        }

                }
        }

        private GrantApplicationJpa getGrantApplicationByIdAndUser(Long grantApplicationId, Long userId) {
                return applicationRepository.findByIdAndUserId(grantApplicationId, userId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.application.notfound_by_id_and_user",
                                                grantApplicationId, userId));
        }

        private ApplicationStepResponse mapToResponse(GrantApplicationJpa grantApplication) {
                List<ApplicationDocumentResponse> documents = applicationDocumentRepository
                                .findByGrantApplication_Id(grantApplication.getId())
                                .stream()
                                .map(ApplicationDocumentMapper::mapToResponse)
                                .toList();

                Language projectGrantName = this.getProjectGrantName(grantApplication);

                return GrantApplicationMapper.mapToResponse(grantApplication, projectGrantName, documents);
        }

        private void validateApplicationCompletion(GrantApplicationJpa grantApplication) {
                // Check if all required dynamic fields are answered
                List<ProjectDynamicFieldJpa> requiredFields = dynamicFieldRepository
                                .findByProjectAndIsRequiredTrue(grantApplication.getProject());
                List<ApplicationFormAnswersJpa> answers = dynamicFieldAnswerRepository
                                .findByGrantApplication(grantApplication);

                if (answers.size() < requiredFields.size()) {
                        throw new BaseBadRequestException("error.dynamic_fields_required");
                }

                if (grantApplication.isBusinessTypeIsEmpty()) {
                        throw new BaseBadRequestException("error.application.business_type_required");
                }

                if (grantApplication.getProjectDescription() == null
                                || grantApplication.getProjectDescription().trim().isEmpty()) {
                        throw new BaseBadRequestException("error.application.project_description_required");
                }

                // Check if all required documents are uploaded
                // TODO: Implement document validation when document upload is implemented
                // List<ProjectRequiredDocumentJpa> requiredDocuments =
                // requiredDocumentRepository
                // .findByProjectAndIsRequiredTrue(grantApplication.getProject());
        }

        /**
         * บันทึกการส่งข้อมูลแต่ละ step
         */
        private void trackStepSubmission(GrantApplicationJpa grantApplication, ApplicationStep step,
                        DocumentStatus status) {
                LocalDateTime now = LocalDateTime.now();

                // ตรวจสอบว่ามี step tracking อยู่แล้วหรือไม่
                Optional<ApplicationStepTrackingJpa> existingTracking = stepTrackingRepository
                                .findByGrantApplicationAndStep(grantApplication, step);

                ApplicationStepTrackingJpa stepTracking;
                if (existingTracking.isPresent()) {
                        // อัพเดท step tracking ที่มีอยู่
                        stepTracking = existingTracking.get();
                        stepTracking.setSubmittedAt(now);
                        stepTracking.setUpdatedAt(now);
                        stepTracking.setStatus(status);
                } else {
                        // สร้าง step tracking ใหม่
                        stepTracking = ApplicationStepTrackingJpa.builder()
                                        .grantApplication(grantApplication)
                                        .step(step)
                                        .status(status)
                                        .submittedAt(now)
                                        .createdAt(now)
                                        .updatedAt(now)
                                        .build();
                        // Add เข้า collection เพื่อให้ bidirectional relationship ทำงานถูกต้อง
                        grantApplication.getApplicationStepTrackings().add(stepTracking);
                }

                stepTrackingRepository.save(stepTracking);
        }

        private void saveProjectPresentDocument(GrantApplicationJpa savedGrantApplication, Long projectPresentFileId) {
                if (projectPresentFileId == null || projectPresentFileId <= 0L) {
                        return;
                }
                FileUploadJobJpa file = fileUploadJobRepository.findById(projectPresentFileId)
                                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound",
                                                projectPresentFileId));
                file.markAsUsed();
                savedGrantApplication.setProjectPresentDocument(file);
                savedGrantApplication.setUpdatedAt(LocalDateTime.now());
                applicationRepository.save(savedGrantApplication);
        }

        private void saveDocuments(GrantApplicationJpa savedGrantApplication, List<DocumentRequest> documents) {
                for (DocumentRequest document : documents) {
                        FileUploadJobJpa file = null;
                        if (document.getFileId() != null && document.getFileId() > 0L) {
                                file = fileUploadJobRepository.findById(document.getFileId())
                                                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound",
                                                                document.getFileId()));
                        }

                        ProjectDynamicFieldJpa requiredField = dynamicFieldRepository
                                        .findById(document.getRequiredFieldId())
                                        .orElseThrow(() -> new BaseNotFoundException("error.dynamic_form.notfound",
                                                        document.getRequiredFieldId()));

                        ApplicationDocumentJpa applicationDocument = new ApplicationDocumentJpa();
                        applicationDocument.setGrantApplication(savedGrantApplication);
                        applicationDocument.setField(requiredField);
                        applicationDocument.setFile(file);
                        applicationDocumentRepository.save(applicationDocument);
                }
        }

        private void saveDescription(GrantApplicationJpa savedGrantApplication, String projectDescription) {
                savedGrantApplication.setProjectDescription(projectDescription);
                applicationRepository.save(savedGrantApplication);
        }

        private void saveBusinessType(GrantApplicationJpa savedGrantApplication, GrantApplicationStep2Request step2) {
                if (step2.getBusinessTypeIds() != null) {
                        savedGrantApplication.getBusinessTypes().clear();
                        for (int businessTypeId : step2.getBusinessTypeIds()) {
                                BDIAccBusinessTypeJpa businessType = BDIAccBusinessTypeJpa.referenceOf(businessTypeId);
                                savedGrantApplication.getBusinessTypes().add(businessType);
                        }
                }

                if (step2.getSubBusinessTypeIds() != null) {
                        savedGrantApplication.getSubBusinessTypes().clear();
                        for (int subBusinessTypeId : step2.getSubBusinessTypeIds()) {
                                BDIAccIndustryTypeJpa subBusinessType = BDIAccIndustryTypeJpa
                                                .referenceOf(subBusinessTypeId);
                                savedGrantApplication.getSubBusinessTypes().add(subBusinessType);
                        }
                }

                if (step2.getTechSector() != null) {
                        savedGrantApplication.setTechSector(step2.getTechSector());
                }

                applicationRepository.save(savedGrantApplication);
        }

        private boolean isExistingApplication(GrantApplicationRequest request, Long userId, ProjectJpa project) {
                // Check if user already has an application for this project
                Optional<GrantApplicationJpa> existingApplication = applicationRepository.findByProject_IdAndUserId(
                                project.getId(),
                                userId);
                return existingApplication.isPresent();
        }

}
