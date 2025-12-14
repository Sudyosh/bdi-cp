package th.or.bdi.fund.service.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.service.DocumentCodeGeneratorService;
import th.or.bdi.fund.domain.valueobject.CommitteeType;
import th.or.bdi.fund.domain.valueobject.FormSection;
import th.or.bdi.fund.domain.valueobject.NotificationSchedule;
import th.or.bdi.fund.domain.valueobject.Option;
import th.or.bdi.fund.domain.valueobject.OrganizationCodeEnum;
import th.or.bdi.fund.domain.valueobject.ProjectPermission;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.entity.ApplicationFormAnswersJpa;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.DisbursementScheduleJpa;
import th.or.bdi.fund.entity.ExpenseCategoryJpa;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.ProjectCommitteeJpa;
import th.or.bdi.fund.entity.ProjectDocumentJpa;
import th.or.bdi.fund.entity.ProjectDynamicFieldJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.entity.ProjectMapExpenseCategoryJpa;
import th.or.bdi.fund.entity.ProjectRegistrationModeJpa;
import th.or.bdi.fund.entity.ProjectSupportFundJpa;
import th.or.bdi.fund.entity.ProjectTypeJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.ApplicationFormAnswersRepository;
import th.or.bdi.fund.repository.ExpenseCategoryRepository;
import th.or.bdi.fund.repository.ProjectCommitteeRepository;
import th.or.bdi.fund.repository.ProjectDocumentRepository;
import th.or.bdi.fund.repository.ProjectDynamicFieldRepository;
import th.or.bdi.fund.repository.ProjectMapExpenseCategoryRepository;
import th.or.bdi.fund.repository.ProjectRegistrationModeRepository;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.ProjectRepository;
import th.or.bdi.fund.repository.ProjectSupportFundRepository;
import th.or.bdi.fund.repository.ProjectTypeRepository;
import th.or.bdi.fund.repository.UserRepository;
import th.or.bdi.fund.service.file.FileJobService;
import th.or.bdi.fund.service.notificationschedule.NotificationScheduleService;
import th.or.bdi.fund.service.notificationschedule.dto.NotificationScheduleDto.NotificationScheduleResponse;
import th.or.bdi.fund.service.project.dto.DisbursementScheduleDto.DisbursementScheduleRequest;
import th.or.bdi.fund.service.project.dto.ProjectCommitteeDto.ProjectCommitteeRequest;
import th.or.bdi.fund.service.project.dto.ProjectCommitteeDto.ProjectCommitteeResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDocumentRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDocumentResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectMapExpenseCategoryRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectMapExpenseCategoryResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ContractListResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectSearchRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectUpdateRequest;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldRequest;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldResponse;
import th.or.bdi.fund.service.project.dto.ProjectRegistrationModeDto.ProjectRegistrationModeResponse;
import th.or.bdi.fund.service.project.dto.ProjectSupportFundDto.ProjectSupportFundRequest;
import th.or.bdi.fund.service.project.dto.ProjectSupportFundDto.ProjectSupportFundResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;
import th.or.bdi.fund.service.project.mapper.ProjectDynamicFieldMapper;
import th.or.bdi.fund.service.project.mapper.ProjectMapExpenseMapper;
import th.or.bdi.fund.service.project.mapper.ProjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectManagementService {
    private final ProjectRepository projectRepo;
    private final ProjectTypeRepository projectTypeRepo;
    private final ProjectDocumentRepository documentRepo;
    private final ProjectCommitteeRepository committeeRepo;
    private final ProjectDynamicFieldRepository dynamicFieldRepo;
    private final ProjectRegistrationModeRepository registrationModeRepo;
    private final UserRepository userRepo;
    private final ExpenseCategoryRepository expenseCategoryRepo;
    private final FileJobService uploadFileService;
    private final ProjectSupportFundRepository supportFundRepo;
    private final ProjectMapExpenseCategoryRepository expenseMapRepo;
    private final DocumentCodeGeneratorService documentCodeGeneratorService;
    private final NotificationScheduleService notificationScheduleUseCase;
    private final ApplicationFormAnswersRepository applicationFormAnswersRepo;
    private final ProjectManagementSpec projectManagementSpec;
    private final GrantApplicationRepository grantApplicationRepo;

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        ProjectTypeJpa type = requireProjectType(request.getProjectTypeId());

        String projectCode = documentCodeGeneratorService.generateProjectCode(request.getOrganizationCode(),
                request.getFiscalYear());

        FileUploadJobJpa coverImage = null;
        if (request.getCoverImageFileId() != null && request.getCoverImageFileId() > 0L) {
            coverImage = requireFile(request.getCoverImageFileId());
            coverImage.markAsUsed();
        }

        ProjectJpa project = ProjectMapper.toJpa(request, type, projectCode, coverImage);
        project = projectRepo.save(project);

        Integer projectId = project.getId();

        // Documents
        if (request.getProjectDocuments() != null) {
            request.getProjectDocuments().forEach(docReq -> addProjectDocument(projectId,
                    docReq));
        }

        // Review committee
        if (request.getReviewCommittee() != null) {
            request.getReviewCommittee().forEach(rc -> assignCommitteeMember(projectId,
                    rc.getUserId(),
                    CommitteeType.Type.REVIEW_COMMITTEE, rc.getPermissions()));
        }
        // Working committee
        if (request.getWorkingCommittee() != null) {
            request.getWorkingCommittee().forEach(wc -> assignCommitteeMember(projectId,
                    wc.getUserId(),
                    CommitteeType.Type.WORKING_COMMITTEE, wc.getPermissions()));
        }
        // Project managers
        if (request.getProjectManagers() != null) {
            request.getProjectManagers().forEach(pm -> assignCommitteeMember(projectId,
                    pm.getUserId(),
                    CommitteeType.Type.PROJECT_MANAGER, pm.getPermissions()));
        }

        // Director departments
        if (request.getProjectManagers() != null) {
            request.getProjectManagers().forEach(pm -> assignCommitteeMember(projectId,
                    pm.getUserId(),
                    CommitteeType.Type.DIRECTOR_DEPARTMENT, pm.getPermissions()));
        }

        // Legal entity dynamic forms - replace all if provided
        if (request.getDynamicFields() != null) {
            // ตรวจสอบ displayOrder ไม่ให้ซ้ำกันใน project และ formSection เดียวกัน
            validateDisplayOrder(request.getDynamicFields());
            request.getDynamicFields().forEach(df -> addDynamicForm(projectId, df));
        }
        // Registration modes
        if (request.getRegistrationModes() != null &&
                !request.getRegistrationModes().isEmpty()) {
            java.util.List<Long> modeIds = request.getRegistrationModes().stream().map(m -> m.getModeId())
                    .collect(java.util.stream.Collectors.toList());
            setProjectRegistrationModes(projectId, modeIds);
        }

        // สร้างข้อมูลการสนับสนุนทุน
        createProjectSupportFund(projectId, request.getProjectSupportFund());
        // สร้างข้อมูลหมวดจ่าย
        createProjectMapExpenseCategories(projectId,
                request.getProjectMapExpenseCategories());

        // สร้างข้อมูลเอกสารการประกอบการเบิกจ่ายเงินสนับสนุน
        addDynamicForm(projectId, request.getProjectProgressReport());
        addDynamicForm(projectId, request.getProjectClosureApproval());

        // สร้างข้อมูลการแจ้งเตือนวันเบิกจ่าย
        if (request.getPaymentDueNotificationSchedule() != null) {
            notificationScheduleUseCase.createNotificationSchedule(projectId,
                    request.getPaymentDueNotificationSchedule());
        }
        // สร้างข้อมูลการแจ้งเตือนวันหมดสัญญา
        if (request.getContractNotificationSchedule() != null) {
            notificationScheduleUseCase.createNotificationSchedule(projectId,
                    request.getContractNotificationSchedule());
        }

        return getWithDetails(projectId);
    }

    @Transactional
    public void update(Integer id, ProjectUpdateRequest request) {
        // Ensure the project exists before updating
        ProjectJpa projectExisting = requireProject(id);
        ProjectTypeJpa type = requireProjectType(request.getProjectTypeId());

        // ถ้าเปลี่ยน organizationCode หรือ fiscalYear ต้อง generate projectCode ใหม่
        if (!projectExisting.getOrganizationCode().equals(request.getOrganizationCode().name())
                || projectExisting.getFiscalYear() != request.getFiscalYear()) {
            String projectCode = documentCodeGeneratorService.generateProjectCode(request.getOrganizationCode(),
                    request.getFiscalYear());
            projectExisting.setProjectCode(projectCode);
        }

        ProjectMapper.applyToExisting(projectExisting, request, type);

        replaceProjectDocuments(projectExisting, request.getProjectDocuments());

        replaceCommitteeMembers(projectExisting, request.getReviewCommittee(),
                CommitteeType.Type.REVIEW_COMMITTEE);
        replaceCommitteeMembers(projectExisting, request.getWorkingCommittee(),
                CommitteeType.Type.WORKING_COMMITTEE);
        replaceCommitteeMembers(projectExisting, request.getProjectManagers(),
                CommitteeType.Type.PROJECT_MANAGER);
        replaceCommitteeMembers(projectExisting, request.getDirectorOfDepartments(),
                CommitteeType.Type.DIRECTOR_DEPARTMENT);

        // Legal entity dynamic forms
        if (request.getDynamicFields() != null) {
            validateDisplayOrder(request.getDynamicFields());
            updateDynamicForms(projectExisting, request.getDynamicFields());
        }

        // Registration modes
        if (request.getRegistrationModes() != null &&
                !request.getRegistrationModes().isEmpty()) {
            java.util.List<Long> modeIds = request.getRegistrationModes().stream().map(m -> m.getModeId())
                    .collect(java.util.stream.Collectors.toList());
            updateProjectRegistrationModes(projectExisting, modeIds);
        }

        // แก้ไขข้อมูลการสนับสนุนทุน
        if (request.getProjectSupportFund() != null) {
            updateProjectSupportFund(projectExisting, request.getProjectSupportFund());
        }

        // แก้ไขข้อมูลหมวดจ่าย
        if (request.getProjectMapExpenseCategories() != null) {
            updateProjectMapExpenseCategories(projectExisting,
                    request.getProjectMapExpenseCategories());
        }

        // สร้างข้อมูลเอกสารการประกอบการเบิกจ่ายเงินสนับสนุน - replace per section
        if (request.getProjectProgressReport() != null) {
            updateDynamicForm(projectExisting,
                    request.getProjectProgressReport().getId(),
                    request.getProjectProgressReport());
        }
        if (request.getProjectClosureApproval() != null) {
            updateDynamicForm(projectExisting,
                    request.getProjectClosureApproval().getId(),
                    request.getProjectClosureApproval());
        }

        // สร้างข้อมูลการแจ้งเตือนวันเบิกจ่าย
        if (request.getPaymentDueNotificationSchedule() != null) {
            notificationScheduleUseCase.updateNotificationSchedule(projectExisting.getId(),
                    request.getPaymentDueNotificationSchedule());
        }
        // สร้างข้อมูลการแจ้งเตือนวันหมดสัญญา
        if (request.getContractNotificationSchedule() != null) {
            notificationScheduleUseCase.updateNotificationSchedule(projectExisting.getId(),
                    request.getContractNotificationSchedule());
        }

        projectExisting = projectRepo.save(projectExisting);

    }

    public ProjectResponse get(Integer id) {
        long participantCount = projectRepo.countParticipantsByProjectId(id);
        return ProjectMapper.mapToResponse(requireProject(id), participantCount);
    }

    public List<ProjectResponse> list() {
        return projectRepo.findAll().stream().map(project -> {
            long participantCount = projectRepo.countParticipantsByProjectId(project.getId());
            return ProjectMapper.mapToResponse(project, participantCount);
        }).collect(Collectors.toList());
    }

    public Page<ProjectResponse> search(ProjectSearchRequest request, Pageable pageable) {
        Specification<ProjectJpa> spec = projectManagementSpec.findWithPagination(request);
        Page<ProjectJpa> projectPage = projectRepo.findAll(spec, pageable);

        return projectPage.map(project -> {
            long participantCount = projectRepo.countParticipantsByProjectId(project.getId());
            return ProjectMapper.mapToResponse(project, participantCount);
        });
    }

    /**
     * ดึงรายการสัญญาสำหรับแสดงในหน้า Contract List
     * คำนวณ ContractStatus แบบ real-time จาก SubmitDocumentStatus ของผู้ขอทุนทั้งหมด
     * @param projectName ชื่อโครงการ (optional)
     * @param contractStatus สถานะสัญญา (optional) - กรองผลลัพธ์หลังจากคำนวณ
     * @param pageable pagination parameters
     * @return Page ของ ContractListResponse พร้อม rowNumber auto-generated
     */
    public Page<ContractListResponse> getContractList(String projectName,
            ProjectStatus.ContractStatus contractStatus, Pageable pageable) {

        // ดึงโครงการทั้งหมดที่ไม่ถูกลบ
        List<ProjectJpa> allProjects = projectRepo.findAll().stream()
                .filter(p -> p.getStatus() != ProjectStatus.Status.DELETED)
                .filter(p -> projectName == null || projectName.isBlank() ||
                        (p.getProjectFullName() != null && p.getProjectFullName().toLowerCase().contains(projectName.toLowerCase())))
                .toList();

        // คำนวณ ContractStatus แบบ real-time สำหรับแต่ละโครงการ
        List<ProjectJpa> projectsWithCalculatedStatus = allProjects.stream()
                .peek(project -> {
                    var submitDocumentStatuses = grantApplicationRepo.findSubmitDocumentStatusesByProjectId(project.getId());
                    ProjectStatus.ContractStatus calculatedStatus = ProjectStatus.ContractStatus
                            .calculateFromSubmitDocumentStatuses(submitDocumentStatuses);
                    project.setContractStatus(calculatedStatus);
                })
                .filter(project -> contractStatus == null || project.getContractStatus() == contractStatus)
                .toList();

        // ทำ pagination
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), projectsWithCalculatedStatus.size());

        List<ContractListResponse> pagedContent;
        if (start >= projectsWithCalculatedStatus.size()) {
            pagedContent = List.of();
        } else {
            final int startIndex = start;
            pagedContent = projectsWithCalculatedStatus.subList(start, end).stream()
                    .map(project -> {
                        long rowNumber = startIndex + projectsWithCalculatedStatus.subList(start, end).indexOf(project) + 1;
                        return ProjectMapper.mapToContractListResponse(project, rowNumber);
                    })
                    .toList();
        }

        return new org.springframework.data.domain.PageImpl<>(pagedContent, pageable, projectsWithCalculatedStatus.size());
    }

    /**
     * นับจำนวนสัญญาตาม ContractStatus
     * คำนวณ ContractStatus แบบ real-time จาก SubmitDocumentStatus ของผู้ขอทุนทั้งหมด
     * @return List ของ StatusCountResponse สำหรับแต่ละสถานะสัญญา
     */
    public List<StatusCountResponse> getContractStatusCounts() {
        // ดึงโครงการทั้งหมดที่ไม่ถูกลบ
        List<ProjectJpa> allProjects = projectRepo.findAll().stream()
                .filter(p -> p.getStatus() != ProjectStatus.Status.DELETED)
                .toList();

        // คำนวณ ContractStatus แบบ real-time สำหรับแต่ละโครงการ
        List<ProjectStatus.ContractStatus> calculatedStatuses = allProjects.stream()
                .map(project -> {
                    var submitDocumentStatuses = grantApplicationRepo.findSubmitDocumentStatusesByProjectId(project.getId());
                    return ProjectStatus.ContractStatus.calculateFromSubmitDocumentStatuses(submitDocumentStatuses);
                })
                .toList();

        long totalCount = calculatedStatuses.size();
        long processingCount = calculatedStatuses.stream()
                .filter(s -> s == ProjectStatus.ContractStatus.PROCESSING).count();
        long pendingReviewCount = calculatedStatuses.stream()
                .filter(s -> s == ProjectStatus.ContractStatus.PENDING_REVIEW).count();
        long pendingSignoffCount = calculatedStatuses.stream()
                .filter(s -> s == ProjectStatus.ContractStatus.PENDING_SIGNOFF).count();
        long completedCount = calculatedStatuses.stream()
                .filter(s -> s == ProjectStatus.ContractStatus.COMPLETED).count();
        long cancelledCount = calculatedStatuses.stream()
                .filter(s -> s == ProjectStatus.ContractStatus.CANCELLED).count();

        return List.of(
                StatusCountResponse.builder()
                        .label("ทั้งหมด")
                        .value("ALL")
                        .count(totalCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.ContractStatus.PROCESSING.getDescription())
                        .value(ProjectStatus.ContractStatus.PROCESSING.toString())
                        .count(processingCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.ContractStatus.PENDING_REVIEW.getDescription())
                        .value(ProjectStatus.ContractStatus.PENDING_REVIEW.toString())
                        .count(pendingReviewCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.ContractStatus.PENDING_SIGNOFF.getDescription())
                        .value(ProjectStatus.ContractStatus.PENDING_SIGNOFF.toString())
                        .count(pendingSignoffCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.ContractStatus.COMPLETED.getDescription())
                        .value(ProjectStatus.ContractStatus.COMPLETED.toString())
                        .count(completedCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.ContractStatus.CANCELLED.getDescription())
                        .value(ProjectStatus.ContractStatus.CANCELLED.toString())
                        .count(cancelledCount)
                        .build());
    }

    public List<StatusCountResponse> getProjectStatusCounts() {
        return this.countByStatus();
    }

    public List<StatusCountResponse> countByStatus() {
        long totalCount = projectRepo.countAllNotDeletedProjects();
        long waitingForRegistrationCount = projectRepo
                .countByStatus(ProjectStatus.Status.WAITING_FOR_REGISTRATION);
        long openCount = projectRepo.countByStatus(ProjectStatus.Status.OPEN);
        long closedCount = projectRepo.countByStatus(ProjectStatus.Status.CLOSED);
        long fullCount = projectRepo.countByStatus(ProjectStatus.Status.FULL);
        long draftCount = projectRepo.countByStatus(ProjectStatus.Status.DRAFT);
        long deletedCount = projectRepo.countByStatus(ProjectStatus.Status.DELETED);

        return List.of(
                StatusCountResponse.builder()
                        .label("ทั้งหมด")
                        .value("ALL")
                        .count(totalCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.Status.WAITING_FOR_REGISTRATION.getDescription())
                        .value(ProjectStatus.Status.WAITING_FOR_REGISTRATION.toString())
                        .color("#EC920E")
                        .count(waitingForRegistrationCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.Status.OPEN.getDescription())
                        .value(ProjectStatus.Status.OPEN.toString())
                        .color("#364B96")
                        .count(openCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.Status.CLOSED.getDescription())
                        .value(ProjectStatus.Status.CLOSED.toString())
                        .color("#63BE00")
                        .count(closedCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.Status.FULL.getDescription())
                        .value(ProjectStatus.Status.FULL.toString())
                        .color("#DB0000")
                        .count(fullCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.Status.DRAFT.getDescription())
                        .value(ProjectStatus.Status.DRAFT.toString())
                        .color("#D9D9D9")
                        .count(draftCount)
                        .build(),
                StatusCountResponse.builder()
                        .label(ProjectStatus.Status.DELETED.getDescription())
                        .value(ProjectStatus.Status.DELETED.toString())
                        .color("#343536")
                        .count(deletedCount)
                        .build());
    }

    public List<ExpenseCategoryJpa> listExpenseCategories() {
        return expenseCategoryRepo.findAllByIsDeletedFalse();
    }

    public List<Option<String>> listPermissions() {
        return Arrays.stream(ProjectPermission.values())
                .map(p -> new Option<>(p.getDescription(), p.name()))
                .collect(Collectors.toList());
    }

    public List<Option<String>> listOrganizationCodes() {
        return Arrays.stream(OrganizationCodeEnum.values())
                .map(p -> new Option<>(p.name(), p.name()))
                .collect(Collectors.toList());
    }

    public ProjectResponse getWithDetails(Integer id) {
        ProjectJpa existing = requireProject(id);
        List<ProjectRegistrationModeResponse> modes = registrationModeRepo.findByProjects_Id(id).stream()
                .map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
        List<ProjectDocumentResponse> docs = documentRepo.findByProject_Id(id).stream()
                .map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
        List<ProjectCommitteeResponse> committees = committeeRepo.findByProject_Id(id).stream()
                .map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
        List<ProjectDynamicFieldResponse> forms = dynamicFieldRepo.findByProject_Id(id).stream()
                .map(ProjectDynamicFieldMapper::mapToResponse)
                .collect(Collectors.toList());

        ProjectSupportFundResponse supportFundResponse = getProjectSupportFund(id);
        List<ProjectMapExpenseCategoryResponse> expenseCatsResponse = getProjectMapExpenseCategories(id);

        ProjectDynamicFieldResponse progressReport = getProjectProgressReport(id);
        ProjectDynamicFieldResponse closureApproval = getProjectClosureApproval(id);

        NotificationScheduleResponse paymentDueNotificationSchedule = notificationScheduleUseCase
                .getNotificationSchedule(NotificationSchedule.EntityType.PROJECT, id,
                        NotificationSchedule.NotifyType.PAYMENT_DUE);
        NotificationScheduleResponse contractNotificationSchedule = notificationScheduleUseCase
                .getNotificationSchedule(NotificationSchedule.EntityType.PROJECT, id,
                        NotificationSchedule.NotifyType.CONTRACT_END);

        Long participantCount = projectRepo.countParticipantsByProjectId(id);

        return ProjectMapper.mapToResponse(existing, modes, docs, committees, forms, supportFundResponse,
                expenseCatsResponse, progressReport, closureApproval, paymentDueNotificationSchedule,
                contractNotificationSchedule, participantCount);
    }

    @Transactional
    public void deleteProject(Integer id) {
        // soft delete
        ProjectJpa existing = requireProject(id);
        existing.delete();
        projectRepo.save(existing);
    }

    public void assignCommitteeMember(Integer projectId, Long userId, CommitteeType.Type type,
            Set<ProjectPermission> permissions) {
        // Validate project exists
        requireProject(projectId);

        // Validate user exists
        requireUser(userId);

        // Check if user is already assigned to this committee type
        List<ProjectCommitteeJpa> existingCommittees = committeeRepo.findByProject_IdAndCommitteeType(projectId,
                type.toString());
        boolean isAlreadyAssigned = existingCommittees.stream()
                .anyMatch(committee -> committee.getUser() != null && userId.equals(committee.getUser().getId()));

        if (isAlreadyAssigned) {
            throw new BaseBadRequestException("error.committree.already_assigned", userId, type, projectId);
        }

        ProjectCommitteeJpa c = ProjectMapper.mapToDomain(projectId, userId, type, permissions);
        committeeRepo.save(c);

        log.info("Assigned user {} to committee type {} in project {}", userId, type, projectId);
    }

    public void removeCommitteeMember(Integer projectId, Long userId, CommitteeType.Type type) {
        // Validate project exists
        requireProject(projectId);

        // Validate user exists
        requireUser(userId);

        List<ProjectCommitteeJpa> list = committeeRepo.findByProject_IdAndCommitteeType(projectId, type.toString());
        boolean found = false;

        for (ProjectCommitteeJpa c : list) {
            if (c.getUser() != null && userId.equals(c.getUser().getId())) {
                committeeRepo.deleteById(c.getId());
                found = true;
                log.info("Removed user {} from committee type {} in project {}", userId, type, projectId);
            }
        }

        if (!found) {
            throw new BaseNotFoundException("error.committree.notfound", userId, type, projectId);
        }
    }

    public List<ProjectCommitteeResponse> getCommitteeMembers(Integer projectId, CommitteeType.Type type) {
        return committeeRepo.findByProject_IdAndCommitteeType(projectId, type.toString())
                .stream()
                .map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    public void addProjectDocument(Integer projectId, ProjectDocumentRequest document) {
        Long fileId = document.getFileId();
        FileUploadJobJpa file = null;
        if (fileId != null && fileId > 0L) {
            file = uploadFileService.getFileById(fileId);
            file.markAsUsed();
        }

        ProjectDocumentJpa d = ProjectMapper.mapToDomain(projectId, document, file);
        documentRepo.save(d);
    }

    /**
     * จัดการ project documents แบบ replace all
     * ลบของเดิมทั้งหมดก่อน แล้วค่อยเพิ่มเอกสารใหม่ตามที่ส่งมา
     */
    public void replaceProjectDocuments(ProjectJpa project, List<ProjectDocumentRequest> documents) {
        project.getProjectDocuments().clear();

        // เพิ่มเอกสารใหม่ทั้งหมด
        if (documents != null) {
            documents.forEach(docReq -> addProjectDocument(project.getId(), docReq));
        }
    }

    /**
     * จัดการ committee members แบบ replace all สำหรับประเภทที่กำหนด
     */
    public void replaceCommitteeMembers(ProjectJpa project, List<ProjectCommitteeRequest> committees,
            CommitteeType.Type type) {
        project.getProjectCommittees().clear();

        // เพิ่ม committee ใหม่ทั้งหมด
        if (committees != null) {
            committees.forEach(
                    committeeReq -> assignCommitteeMemberForUpdate(project.getId(), committeeReq.getUserId(), type,
                            committeeReq.getPermissions()));
        }
    }

    public void updateProjectDocument(Integer projectId, Long documentId, ProjectDocumentRequest document) {
        ProjectDocumentJpa existing = requireResource(documentRepo.findById(documentId).orElse(null),
                "project.document",
                documentId);
        validateProjectOwnership(projectId, existing.getProject().getId(), "Document", documentId);

        Long fileId = document.getFileId();
        FileUploadJobJpa file = null;
        if (fileId != null && fileId > 0L) {
            file = uploadFileService.getFileById(fileId);
            file.markAsUsed();
        }

        ProjectMapper.applyToExisting(existing, document, file);
        documentRepo.save(existing);
    }

    public void removeProjectDocument(Integer projectId, Long documentId) {
        ProjectDocumentJpa existing = requireResource(documentRepo.findById(documentId).orElse(null),
                "project.document",
                documentId);
        validateProjectOwnership(projectId, existing.getProject().getId(), "Document", documentId);

        documentRepo.deleteById(documentId);
    }

    public List<ProjectDocumentResponse> getProjectDocuments(Integer projectId) {
        return documentRepo.findByProject_Id(projectId).stream().map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    public void addDynamicForm(Integer projectId, ProjectDynamicFieldRequest form) {
        // Validate project exists
        requireProject(projectId);

        FileUploadJobJpa file = null;

        // Validate file exists if exampleFileId is provided
        if (form.getExampleFileId() != null && form.getExampleFileId() > 0L) {
            file = requireFile(form.getExampleFileId());
            file.markAsUsed();
        }

        ProjectDynamicFieldJpa f = ProjectDynamicFieldMapper.mapToJpa(projectId, form, file);
        dynamicFieldRepo.save(f);

        log.info("Added dynamic form {} to project {}", form.getFieldName(), projectId);
    }

    public void updateDynamicForms(ProjectJpa project, List<ProjectDynamicFieldRequest> forms) {
        if (forms != null) {
            forms.forEach(form -> updateDynamicForm(project, form.getId(), form));
        }
    }

    public void updateDynamicForm(Integer projectId, Long formId, ProjectDynamicFieldRequest form) {
        ProjectJpa project = requireProject(projectId);
        this.updateDynamicForm(project, formId, form);
    }

    public void removeDynamicForm(Integer projectId, Long formId) {
        ProjectDynamicFieldJpa existing = requireResource(dynamicFieldRepo.findById(formId).orElse(null),
                "dynamic_form",
                formId);
        validateProjectOwnership(projectId, existing.getProject().getId(), "Dynamic form", formId);

        dynamicFieldRepo.deleteById(formId);
    }

    public List<ProjectDynamicFieldResponse> getDynamicForms(Integer projectId, FormSection section, Long userId) {

        List<ProjectDynamicFieldJpa> fields = dynamicFieldRepo
                .findByProject_IdAndFormSection(projectId, section.toString());

        // ถ้าเป็นผู้ยื่นคำขอเข้าร่วมโครงการ → ดึงคำตอบจากฐานข้อมูล
        if (userId != null) {
            List<ApplicationFormAnswersJpa> answers = applicationFormAnswersRepo.findByFieldIdsAndUserIdAndProjectId(
                    fields.stream().map(ProjectDynamicFieldJpa::getId).collect(Collectors.toList()), userId, projectId);

            List<ProjectDynamicFieldResponse> responses = new ArrayList<>();
            for (ProjectDynamicFieldJpa field : fields) {
                ApplicationFormAnswersJpa answer = answers.stream()
                        .filter(a -> a.getField().getId().equals(field.getId()))
                        .findFirst()
                        .orElse(null);
                if (answer != null) {
                    ProjectDynamicFieldResponse response = ProjectDynamicFieldMapper.mapToResponse(field);
                    response.setAnswerText(answer.getAnswerText());
                    responses.add(response);
                } else {
                    responses.add(ProjectDynamicFieldMapper.mapToResponse(field));
                }
            }
            return responses;
        } else {
            return fields.stream().map(ProjectDynamicFieldMapper::mapToResponse).collect(Collectors.toList());
        }
    }

    public void setProjectRegistrationModes(Integer projectId, List<Long> modeIds) {
        ProjectJpa existing = requireProject(projectId);
        Set<ProjectRegistrationModeJpa> modes = modeIds.stream()
                .map(modeId -> {
                    ProjectRegistrationModeJpa mode = registrationModeRepo.findById(modeId).orElse(null);
                    if (mode == null)
                        throw new BaseNotFoundException("error.registration_mode.notfound", modeId);
                    return mode;
                })
                .collect(Collectors.toSet());

        existing.setProjectRegistrationModes(modes);
        projectRepo.save(existing);
    }

    public List<ProjectRegistrationModeResponse> getProjectRegistrationModes(Integer projectId) {
        return registrationModeRepo.findByProjects_Id(projectId).stream()
                .map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ProjectRegistrationModeResponse> getProjectRegistrationModes() {
        return registrationModeRepo.findAll().stream()
                .map(ProjectMapper::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * มอบหมายผู้ใช้ให้กับคณะกรรมการสำหรับการอัปเดต (ไม่ตรวจสอบ duplicate)
     */
    private void assignCommitteeMemberForUpdate(Integer projectId, Long userId, CommitteeType.Type type,
            Set<ProjectPermission> permissions) {
        // Validate project exists
        requireProject(projectId);

        // Validate user exists
        requireUser(userId);

        ProjectCommitteeJpa c = ProjectMapper.mapToDomain(projectId, userId, type, permissions);
        committeeRepo.save(c);

        log.info("Assigned user {} to committee type {} in project {} (for update)", userId, type, projectId);
    }

    /**
     * ตรวจสอบว่า displayOrder ไม่ซ้ำกันใน project และ formSection เดียวกัน
     */
    private void validateDisplayOrder(List<ProjectDynamicFieldRequest> forms) {
        if (forms == null) {
            return; // ถ้าไม่มี forms ให้ผ่าน
        }

        Map<String, Set<Integer>> sectionOrderMap = new HashMap<>();

        for (ProjectDynamicFieldRequest field : forms) {
            String section = field.getFormSection().toString();
            Integer order = field.getDisplayOrder();

            // ถ้า section ยังไม่มีใน map ให้เพิ่มใหม่
            sectionOrderMap.putIfAbsent(section, new HashSet<>());

            // ถ้ามี order ซ้ำใน section เดียวกัน → throw error
            if (!sectionOrderMap.get(section).add(order)) {
                throw new BaseBadRequestException("error.dynamic_form.display_order.duplicate", order, section);
            }
        }

    }

    private void updateDynamicForm(ProjectJpa project, Long formId, ProjectDynamicFieldRequest form) {
        log.info("form id: {}", formId);

        Set<ProjectDynamicFieldJpa> existingForms = project.getProjectDynamicFields();

        // ลบฟอร์มที่ไม่มีใน request
        existingForms.removeIf(
                f -> form.getId() != null && form.getId() > 0L && form.getId() != f.getId() && existingForms.stream()
                        .noneMatch(req -> Objects.equals(req.getId(), f.getId())));

        // อัปเดตหรือเพิ่มฟอร์มใหม่
        FileUploadJobJpa file = null;
        if (formId == null) {
            if (form.getExampleFileId() != null && form.getExampleFileId() > 0L) {
                file = requireFile(form.getExampleFileId());
                file.markAsUsed();
            }
            ProjectDynamicFieldJpa f = ProjectDynamicFieldMapper.mapToJpa(project.getId(), form, file);
            existingForms.add(f);
        } else {
            ProjectDynamicFieldJpa existing = existingForms.stream()
                    .filter(f -> f.getId().equals(formId))
                    .findFirst()
                    .orElseThrow(() -> new BaseNotFoundException("error.dynamic_form.notfound", formId));

            validateProjectOwnership(project.getId(), existing.getProject().getId(), "Dynamic form", formId);

            // Validate file exists if exampleFileId is provided
            if (form.getExampleFileId() != null && form.getExampleFileId() > 0L) {
                file = requireFile(form.getExampleFileId());
                file.markAsUsed();
            }

            ProjectDynamicFieldMapper.applyToExisting(existing, form, file);

            log.info("Updated dynamic form {} in project {}", form.getFieldName(), project.getId());
        }
    }

    private void updateProjectRegistrationModes(ProjectJpa project, List<Long> modeIds) {
        Set<ProjectRegistrationModeJpa> existingModes = project.getProjectRegistrationModes();

        // ลบทุกรูปแบบการเข้ารับสมัครที่ไม่มีใน request
        existingModes.removeIf(m -> modeIds.stream()
                .noneMatch(req -> Objects.equals(req, m.getId())));

        // อัปเดตหรือเพิ่มรูปแบบการเข้ารับสมัครใหม่
        existingModes.addAll(modeIds.stream()
                .map(modeId -> {
                    ProjectRegistrationModeJpa mode = registrationModeRepo.findById(modeId).orElseThrow(
                            () -> new BaseNotFoundException("error.registration_mode.notfound", modeId));
                    return mode;
                })
                .collect(Collectors.toSet()));

        project.setProjectRegistrationModes(existingModes);
    }

    private void createProjectSupportFund(Integer projectId, ProjectSupportFundRequest request) {
        request.getDisbursementSchedules().forEach(d -> {
            // check sum of percent is not more than 100
            if (request.getDisbursementSchedules().stream()
                    .map(DisbursementScheduleRequest::getPercent)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new BaseBadRequestException("error.disbursement_schedule.percent_sum_more_than_100");
            }

            // check installmentNo is unique
            if (request.getDisbursementSchedules().stream()
                    .map(DisbursementScheduleRequest::getInstallmentNo)
                    .collect(Collectors.toSet()).size() != request.getDisbursementSchedules().size()) {
                throw new BaseBadRequestException("error.disbursement_schedule.duplicate_installment_no");
            }
        });

        ProjectSupportFundJpa psf = ProjectMapper.mapToJpa(ProjectJpa.referenceOf(projectId), request);

        // Create disbursement schedules and set the projectSupportFund reference
        List<DisbursementScheduleJpa> disbursementSchedules = request.getDisbursementSchedules().stream()
                .map(d -> {
                    FileUploadJobJpa exampleFile = requireFile(d.getExampleFileId());
                    exampleFile.markAsUsed();
                    return ProjectMapper.toJpa(d, exampleFile);
                })
                .peek(schedule -> schedule.setProjectSupportFund(psf))
                .collect(Collectors.toList());

        psf.setDisbursementSchedules(disbursementSchedules);

        supportFundRepo.save(psf);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    private void updateProjectSupportFund(ProjectJpa project, ProjectSupportFundRequest request) {
        ProjectSupportFundJpa psf = project.getProjectSupportFund();

        psf.setTotalSupportAmount(request.getTotalSupportAmount());
        psf.setMaxApprovedProjects(request.getMaxApprovedProjects());
        psf.setMaxSupportPerProject(request.getMaxSupportPerProject());

        // อัปเดต disbursement schedules แบบ update/insert/delete
        List<DisbursementScheduleJpa> existingSchedules = psf.getDisbursementSchedules();

        // ลบอันที่ไม่มีใน request
        existingSchedules.removeIf(ds -> request.getDisbursementSchedules().stream()
                .noneMatch(req -> Objects.equals(req.getId(), ds.getId())));

        // อัปเดตหรือเพิ่มอันใหม่
        for (DisbursementScheduleRequest req : request.getDisbursementSchedules()) {
            if (req.getId() != null) {
                // อัปเดต record เดิม
                DisbursementScheduleJpa existing = existingSchedules.stream()
                        .filter(ds -> ds.getId().equals(req.getId()))
                        .findFirst()
                        .orElseThrow(
                                () -> new BaseNotFoundException("error.disbursement_schedule.notfound", req.getId()));

                FileUploadJobJpa exampleFile = requireFile(req.getExampleFileId());
                exampleFile.markAsUsed();

                ProjectMapper.applyToExisting(existing, req, exampleFile);
            } else {
                // เพิ่มใหม่
                FileUploadJobJpa exampleFile = requireFile(req.getExampleFileId());
                exampleFile.markAsUsed();

                DisbursementScheduleJpa newSchedule = ProjectMapper.toJpa(req, exampleFile);

                newSchedule.setProjectSupportFund(psf); // Set the parent relationship
                existingSchedules.add(newSchedule);
            }
        }
    }

    private ProjectSupportFundResponse getProjectSupportFund(Integer projectId) {
        ProjectSupportFundJpa supportFund = supportFundRepo.findByProject_Id(projectId);
        return ProjectMapper.mapToResponse(supportFund);
    }

    private void createProjectMapExpenseCategories(Integer projectId, List<ProjectMapExpenseCategoryRequest> request) {
        List<ProjectMapExpenseCategoryJpa> categories = request.stream()
                .map(r -> ProjectMapExpenseMapper.mapToJpa(ProjectJpa.referenceOf(projectId), r))
                .collect(Collectors.toList());
        expenseMapRepo.saveAll(categories);
    }

    private void updateProjectMapExpenseCategories(ProjectJpa project, List<ProjectMapExpenseCategoryRequest> request) {
        Set<ProjectMapExpenseCategoryJpa> existingCategories = project.getProjectMapExpenseCategories();
        // ลบหมวดจ่ายที่ไม่มีใน request
        existingCategories.removeIf(c -> request.stream()
                .noneMatch(req -> Objects.equals(req.getId(), c.getId())));

        // อัปเดตหรือเพิ่มหมวดจ่ายใหม่
        for (ProjectMapExpenseCategoryRequest req : request) {
            if (req.getId() != null) {
                ProjectMapExpenseCategoryJpa existing = existingCategories.stream()
                        .filter(c -> c.getId().equals(req.getId()))
                        .findFirst()
                        .orElseThrow(() -> new BaseNotFoundException("error.project_map_expense_category.notfound",
                                req.getId()));
                ProjectMapExpenseMapper.applyToExisting(existing, req);
            } else {
                ProjectMapExpenseCategoryJpa newCategory = ProjectMapExpenseMapper.mapToJpa(project, req);
                existingCategories.add(newCategory);
            }
        }
    }

    private List<ProjectMapExpenseCategoryResponse> getProjectMapExpenseCategories(Integer projectId) {
        List<ProjectMapExpenseCategoryJpa> categories = expenseMapRepo.findByProject_Id(projectId);

        categories.forEach(c -> {
            log.info("Category: {}", c.getCategory().getName());
        });

        List<ProjectMapExpenseCategoryResponse> categoriesResponse = categories.stream()
                .map(ProjectMapExpenseMapper::mapToResponse)
                .collect(Collectors.toList());
        return categoriesResponse;
    }

    private ProjectDynamicFieldResponse getProjectProgressReport(Integer projectId) {
        return dynamicFieldRepo
                .findByProject_IdAndFormSection(projectId, FormSection.PROJECT_PROGRESS_REPORT.toString())
                .stream()
                .map(ProjectDynamicFieldMapper::mapToResponse)
                .findFirst()
                .orElse(null);
    }

    private ProjectDynamicFieldResponse getProjectClosureApproval(Integer projectId) {
        return dynamicFieldRepo
                .findByProject_IdAndFormSection(projectId, FormSection.PROJECT_CLOSURE_APPROVAL.toString())
                .stream()
                .map(ProjectDynamicFieldMapper::mapToResponse)
                .findFirst()
                .orElse(null);
    }

    private void validateProjectOwnership(Integer projectId, Integer resourceProjectId, String resourceType,
            Long resourceId) {
        if (!resourceProjectId.equals(projectId)) {
            throw new BaseBadRequestException("error.resource.not_belong", resourceType, resourceId, projectId);
        }
    }

    private <T, ID extends Number> T requireResource(T resource, String resourceType, ID resourceId) {
        if (resource == null) {
            throw new BaseNotFoundException(String.format("error.%s.notfound", resourceType), resourceId);
        }
        return resource;
    }

    private ProjectTypeJpa requireProjectType(Integer id) {
        return requireResource(projectTypeRepo.findById(id).orElse(null), "project.type", id);
    }

    private ProjectJpa requireProject(Integer id) {
        ProjectJpa project = requireResource(projectRepo.findById(id).orElse(null), "project", id);
        return project;
    }

    private BDIUserJpa requireUser(Long id) {
        return requireResource(userRepo.findById(id).orElse(null), "user", id);
    }

    private FileUploadJobJpa requireFile(Long id) {
        return requireResource(uploadFileService.getFileById(id), "file", id);
    }

    /**
     * อัพเดต ContractStatus ของโครงการ
     * คำนวณจาก SubmitDocumentStatus ของผู้ขอทุนทั้งหมดในโครงการ
     *
     * Logic:
     * - PROCESSING: มีอย่างน้อย 1 คนเป็น รอเอกสาร
     * - PENDING_REVIEW: มีอย่างน้อย 1 คนเป็น รอตรวจสอบ หรือ ส่งกลับแก้ไข (และไม่มีรอเอกสาร)
     * - PENDING_SIGNOFF: ทุกคนเป็น ผ่านการตรวจสอบ หรือ ยืนยันสละสิทธิ์ หรือ ขอสละสิทธิ์
     * - COMPLETED: ทุกคนเป็น ทำสัญญาเสร็จสิ้น หรือ ยืนยันสละสิทธิ์ หรือ ขอสละสิทธิ์
     *
     * @param projectId รหัสโครงการ
     */
    @Transactional
    public void updateContractStatus(Integer projectId) {
        ProjectJpa project = requireProject(projectId);

        // ดึง submitDocumentStatus ทั้งหมดของผู้ผ่านคัดเลือกในโครงการ
        var submitDocumentStatuses = grantApplicationRepo.findSubmitDocumentStatusesByProjectId(projectId);

        // คำนวณ ContractStatus ใหม่
        ProjectStatus.ContractStatus newStatus = ProjectStatus.ContractStatus
                .calculateFromSubmitDocumentStatuses(submitDocumentStatuses);

        // อัพเดต ContractStatus
        project.setContractStatus(newStatus);
        projectRepo.save(project);

        log.info("Updated ContractStatus for project {} to {}", projectId, newStatus);
    }

}
