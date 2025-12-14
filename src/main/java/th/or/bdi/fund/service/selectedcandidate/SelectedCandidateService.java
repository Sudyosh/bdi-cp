package th.or.bdi.fund.service.selectedcandidate;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.CandidateStatus;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.entity.ApplicationStepTrackingJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantDisbursementPlanJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.GrantDisbursementPlanRepository;
import th.or.bdi.fund.repository.GrantWithdrawalRepository;
import th.or.bdi.fund.repository.ProjectRepository;
import th.or.bdi.fund.service.project.ProjectManagementService;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.ReviewDocumentRequest;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.ReviewDocumentResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.ReviewPageResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.ApproveAllDocumentsRequest;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.ApproveAllDocumentsResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.CandidateStatusCountResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.ProjectInfoResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.SelectedCandidateListResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.SelectedCandidatePageResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.SelectedCandidateDto.SelectionDetailResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverDetailResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverListResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverReviewRequest;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverReviewResponse;
import th.or.bdi.fund.service.selectedcandidate.mapper.ReviewMapper;
import th.or.bdi.fund.service.selectedcandidate.mapper.SelectedCandidateMapper;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.WithdrawalStatus;
import th.or.bdi.fund.entity.GrantWithdrawalJpa;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SelectedCandidateService {

    private final ProjectRepository projectRepository;
    private final GrantApplicationRepository applicationRepository;
    private final GrantDisbursementPlanRepository disbursementPlanRepository;
    private final GrantWithdrawalRepository withdrawalRepository;
    private final ProjectManagementService projectManagementService;

    /**
     * ดึงข้อมูลโครงการทุนและจำนวนตามสถานะ
     */
    public SelectedCandidatePageResponse getProjectInfoAndStatusCounts(Integer projectId) {
        ProjectJpa project = projectRepository.findById(projectId)
                .orElseThrow(() -> new BaseNotFoundException("error.project.notfound", projectId));

        ProjectInfoResponse projectInfo = SelectedCandidateMapper.mapToProjectInfoResponse(project);
        List<CandidateStatusCountResponse> statusCounts = getStatusCounts(projectId);

        return SelectedCandidatePageResponse.builder()
                .projectInfo(projectInfo)
                .statusCounts(statusCounts)
                .build();
    }

    /**
     * ดึงข้อมูลโครงการทุน
     */
    public ProjectInfoResponse getProjectInfo(Integer projectId) {
        ProjectJpa project = projectRepository.findById(projectId)
                .orElseThrow(() -> new BaseNotFoundException("error.project.notfound", projectId));

        return SelectedCandidateMapper.mapToProjectInfoResponse(project);
    }

    /**
     * ค้นหารายชื่อผู้ผ่านคัดเลือก
     * คำนวณ SubmitDocumentStatus แบบ real-time จาก DocumentStatus ของเอกสารทั้งหมด
     */
    public Page<SelectedCandidateListResponse> searchSelectedCandidates(
            Integer projectId,
            String keyword,
            ApplicationStatus.SubmitDocumentStatus status,
            Pageable pageable) {

        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงผู้ผ่านคัดเลือกทั้งหมด (ไม่กรองด้วย status ก่อน)
        Page<GrantApplicationJpa> applications = applicationRepository.findSelectedCandidatesByProjectId(
                projectId, keyword, null, pageable);

        // คำนวณ SubmitDocumentStatus real-time และกรอง
        return applications.map(app -> {
            // คำนวณ SubmitDocumentStatus real-time
            calculateAndSetSubmitDocumentStatus(app);

            long rowNumber = (long) pageable.getPageNumber() * pageable.getPageSize()
                    + applications.getContent().indexOf(app) + 1;
            return SelectedCandidateMapper.mapToSelectedCandidateListResponse(app, rowNumber);
        });
    }

    /**
     * คำนวณและ set SubmitDocumentStatus แบบ real-time
     */
    private void calculateAndSetSubmitDocumentStatus(GrantApplicationJpa application) {
        // รวบรวม DocumentStatus ทั้งหมด
        java.util.List<DocumentStatus> allDocumentStatuses = new java.util.ArrayList<>();

        // 1. จาก ApplicationStepTracking
        if (application.getApplicationStepTrackings() != null) {
            for (ApplicationStepTrackingJpa tracking : application.getApplicationStepTrackings()) {
                allDocumentStatuses.add(tracking.getStatus());
            }
        }

        // 2. จาก DisbursementPlan
        GrantDisbursementPlanJpa disbursementPlan = disbursementPlanRepository
                .findByGrantApplicationId(application.getId())
                .orElse(null);
        if (disbursementPlan != null && disbursementPlan.getStatus() != null) {
            allDocumentStatuses.add(disbursementPlan.getStatus());
        }

        // คำนวณ SubmitDocumentStatus ใหม่
        ApplicationStatus.SubmitDocumentStatus calculatedStatus = ApplicationStatus.SubmitDocumentStatus
                .calculateFromDocumentStatuses(allDocumentStatuses, application.getSubmitDocumentStatus());

        // Set ค่าใหม่ (ไม่บันทึก database - แค่แสดงผล)
        application.setSubmitDocumentStatus(calculatedStatus);
    }

    /**
     * นับจำนวนผู้ผ่านคัดเลือกตามสถานะ
     * คำนวณ SubmitDocumentStatus แบบ real-time จาก DocumentStatus ของเอกสารทั้งหมด
     */
    public List<CandidateStatusCountResponse> getStatusCounts(Integer projectId) {
        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงผู้ผ่านคัดเลือกทั้งหมด
        List<GrantApplicationJpa> allCandidates = applicationRepository
                .findByProjectIdAndApprovalDocumentNotNullAndConfirmWithdrawal(projectId);

        // คำนวณ SubmitDocumentStatus real-time สำหรับแต่ละคน
        List<ApplicationStatus.SubmitDocumentStatus> calculatedStatuses = allCandidates.stream()
                .map(app -> {
                    calculateAndSetSubmitDocumentStatus(app);
                    return app.getSubmitDocumentStatus();
                })
                .toList();

        List<CandidateStatusCountResponse> statusCounts = new ArrayList<>();

        // ทั้งหมด
        long totalCount = calculatedStatuses.size();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label("ทั้งหมด")
                .value("ALL")
                .count(totalCount)
                .color("#364B96")
                .build());

        // รอเอกสาร
        long pendingDocumentCount = calculatedStatuses.stream()
                .filter(s -> s == null || s == ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_DOCUMENT)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.PENDING_DOCUMENT.getDescription())
                .value(CandidateStatus.PENDING_DOCUMENT.name())
                .count(pendingDocumentCount)
                .color(CandidateStatus.PENDING_DOCUMENT.getColor())
                .build());

        // รอตรวจสอบ
        long pendingReviewCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_REVIEW
                        || s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_PENDING_REVIEW)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.PENDING_REVIEW.getDescription())
                .value(CandidateStatus.PENDING_REVIEW.name())
                .count(pendingReviewCount)
                .color(CandidateStatus.PENDING_REVIEW.getColor())
                .build());

        // ส่งกลับแก้ไข
        long returnedForRevisionCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_RETURNED_FOR_REVISION
                        || s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_RETURNED_FOR_REVISION)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.RETURNED_FOR_REVISION.getDescription())
                .value(CandidateStatus.RETURNED_FOR_REVISION.name())
                .count(returnedForRevisionCount)
                .color(CandidateStatus.RETURNED_FOR_REVISION.getColor())
                .build());

        // ผ่านการตรวจสอบ
        long passedReviewCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_PASSED_REVIEW
                        || s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_WAIR_FOR_SIGNOFF)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.PASSED_REVIEW.getDescription())
                .value(CandidateStatus.PASSED_REVIEW.name())
                .count(passedReviewCount)
                .color(CandidateStatus.PASSED_REVIEW.getColor())
                .build());

        // ทำสัญญาเสร็จสิ้น
        long contractCompletedCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_COMPLETED)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.CONTRACT_COMPLETED.getDescription())
                .value(CandidateStatus.CONTRACT_COMPLETED.name())
                .count(contractCompletedCount)
                .color(CandidateStatus.CONTRACT_COMPLETED.getColor())
                .build());

        // ขอสละสิทธิ์
        long requestWithdrawalCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_WITHDRAWN
                        || s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_WITHDRAWN)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.REQUEST_WITHDRAWAL.getDescription())
                .value(CandidateStatus.REQUEST_WITHDRAWAL.name())
                .count(requestWithdrawalCount)
                .color(CandidateStatus.REQUEST_WITHDRAWAL.getColor())
                .build());

        // ยืนยันสละสิทธิ์
        long confirmWithdrawalCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL
                        || s == ApplicationStatus.SubmitDocumentStatus.CONTRACT_CONFIRM_WITHDRAWAL)
                .count();
        statusCounts.add(CandidateStatusCountResponse.builder()
                .label(CandidateStatus.CONFIRM_WITHDRAWAL.getDescription())
                .value(CandidateStatus.CONFIRM_WITHDRAWAL.name())
                .count(confirmWithdrawalCount)
                .color(CandidateStatus.CONFIRM_WITHDRAWAL.getColor())
                .build());

        return statusCounts;
    }

    /**
     * ดาวน์โหลดข้อมูลผู้ผ่านคัดเลือก (สำหรับ export)
     */
    public List<SelectedCandidateListResponse> getAllSelectedCandidates(Integer projectId) {
        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        List<GrantApplicationJpa> applications = applicationRepository
                .findByProjectIdAndApprovalDocumentNotNullAndConfirmWithdrawal(projectId);

        List<SelectedCandidateListResponse> result = new ArrayList<>();
        long rowNumber = 1;
        for (GrantApplicationJpa app : applications) {
            result.add(SelectedCandidateMapper.mapToSelectedCandidateListResponse(app, rowNumber++));
        }
        return result;
    }

    // ================== Selection Detail Methods ==================

    /**
     * ดึงรายละเอียดผู้ผ่านคัดเลือก
     */
    public SelectionDetailResponse getSelectionDetail(Integer projectId, Long applicationId) {
        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        // ตรวจสอบว่าเป็นผู้ผ่านคัดเลือก (มี approvalDocument และ confirmApproveDocument = true)
        if (application.getApprovalDocument() == null || !Boolean.TRUE.equals(application.getConfirmApproveDocument())) {
            throw new BaseNotFoundException("error.application.not.selected.candidate", applicationId);
        }

        return SelectedCandidateMapper.mapToSelectionDetailResponse(application);
    }

    // ================== Review Page Methods ==================

    /**
     * ดึงข้อมูลหน้าตรวจสอบ (งวดงานและแผนรายการเบิกเงินสนับสนุน, รายการเอกสาร)
     */
    public ReviewPageResponse getReviewPage(Integer projectId, Long applicationId, String selectedDocumentType) {
        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        // ดึงข้อมูล disbursement plan
        GrantDisbursementPlanJpa disbursementPlan = disbursementPlanRepository
                .findByGrantApplicationId(applicationId)
                .orElse(null);

        // Default selected document type
        if (selectedDocumentType == null || selectedDocumentType.isBlank()) {
            selectedDocumentType = "FINANCIAL_PLAN";
        }

        return ReviewMapper.mapToReviewPageResponse(application, disbursementPlan, selectedDocumentType);
    }

    /**
     * พิจารณาเอกสาร (ผ่านพิจารณา / แก้ไขเอกสาร)
     */
    @Transactional
    public ReviewDocumentResponse reviewDocument(
            Integer projectId,
            Long applicationId,
            String documentType,
            ReviewDocumentRequest request) {

        // Validate request
        if (request.getDecision() == null || request.getDecision().isBlank()) {
            throw new BaseBadRequestException("error.review.decision.required");
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        DocumentStatus newStatus;
        if ("APPROVED".equals(request.getDecision())) {
            newStatus = DocumentStatus.DOCUMENTS_COMPLETED;
        } else if ("RETURNED_FOR_REVISION".equals(request.getDecision())) {
            newStatus = DocumentStatus.RETURNED_FOR_REVISION;
        } else {
            throw new BaseBadRequestException("error.review.invalid.decision");
        }

        // อัพเดทสถานะตามประเภทเอกสาร
        if ("FINANCIAL_PLAN".equals(documentType)) {
            // อัพเดท disbursement plan
            GrantDisbursementPlanJpa disbursementPlan = disbursementPlanRepository
                    .findByGrantApplicationId(applicationId)
                    .orElseThrow(() -> new BaseNotFoundException("error.disbursement.plan.notfound", applicationId));

            disbursementPlan.setStatus(newStatus);
            disbursementPlan.setReviewerComment(request.getComment());
            if (request.getRevisionDueDate() != null) {
                disbursementPlan.setRevisionDueDate(request.getRevisionDueDate().atStartOfDay());
            }
            disbursementPlanRepository.save(disbursementPlan);

        } else if (documentType != null && documentType.startsWith("DOCUMENT_")) {
            // อัพเดท application step tracking
            String docNumberStr = documentType.replace("DOCUMENT_", "");
            int docNumber = Integer.parseInt(docNumberStr);

            List<ApplicationStepTrackingJpa> trackings = new ArrayList<>(application.getApplicationStepTrackings());
            if (docNumber > 0 && docNumber <= trackings.size()) {
                ApplicationStepTrackingJpa tracking = trackings.get(docNumber - 1);
                tracking.setStatus(newStatus);
                tracking.setReviewerComment(request.getComment());
                if (request.getRevisionDueDate() != null) {
                    tracking.setRevisionDueDate(request.getRevisionDueDate().atStartOfDay());
                }
            }
            applicationRepository.save(application);
        } else {
            throw new BaseBadRequestException("error.review.invalid.document.type");
        }

        // อัพเดท SubmitDocumentStatus ของผู้ขอทุน
        updateSubmitDocumentStatus(applicationId);

        Language newStatusLang = new Language(newStatus.name(), newStatus.getDescription());
        String statusColor = th.or.bdi.fund.service.selectedcandidate.dto.ReviewDto.getStatusColor(newStatus.name());

        return ReviewDocumentResponse.builder()
                .success(true)
                .message("บันทึกผลการพิจารณาเรียบร้อย")
                .newStatus(newStatusLang)
                .newStatusColor(statusColor)
                .build();
    }

    // ================== Approve All Documents Methods ==================

    /**
     * ผ่านทุกกรณี (อัพเดทสถานะเอกสารทั้งหมดเป็น DOCUMENTS_COMPLETED)
     */
    @Transactional
    public ApproveAllDocumentsResponse approveAllDocuments(
            Integer projectId,
            Long applicationId,
            ApproveAllDocumentsRequest request) {

        // Validate request - ทุก field เป็น required
        if (request.getReason() == null || request.getReason().isBlank()) {
            throw new BaseBadRequestException("error.reason.required");
        }
        if (request.getContractNumber() == null || request.getContractNumber().isBlank()) {
            throw new BaseBadRequestException("error.contract.number.required");
        }
        if (request.getSignedDate() == null) {
            throw new BaseBadRequestException("error.signed.date.required");
        }
        if (request.getFileId() == null) {
            throw new BaseBadRequestException("error.file.id.required");
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        int updatedCount = 0;

        // อัพเดท disbursement plan status เป็น DOCUMENTS_COMPLETED
        GrantDisbursementPlanJpa disbursementPlan = disbursementPlanRepository
                .findByGrantApplicationId(applicationId)
                .orElse(null);
        if (disbursementPlan != null) {
            disbursementPlan.setStatus(DocumentStatus.DOCUMENTS_COMPLETED);
            disbursementPlan.setReviewerComment(request.getReason());
            disbursementPlanRepository.save(disbursementPlan);
            updatedCount++;
        }

        // อัพเดท application step trackings ทั้งหมดเป็น DOCUMENTS_COMPLETED
        for (ApplicationStepTrackingJpa tracking : application.getApplicationStepTrackings()) {
            tracking.setStatus(DocumentStatus.DOCUMENTS_COMPLETED);
            tracking.setReviewerComment(request.getReason());
            updatedCount++;
        }

        // อัพเดท submitDocumentStatus เป็น CONTRACT_COMPLETED
        application.setSubmitDocumentStatusAndUpdate(ApplicationStatus.SubmitDocumentStatus.CONTRACT_COMPLETED);

        applicationRepository.save(application);

        // อัพเดท ContractStatus ของโครงการ
        projectManagementService.updateContractStatus(projectId);

        log.info("Approved all documents for application {} with contract number: {}, fileId: {}",
                applicationId, request.getContractNumber(), request.getFileId());

        return ApproveAllDocumentsResponse.builder()
                .success(true)
                .message("ผ่านทุกกรณีเรียบร้อย")
                .updatedDocumentCount(updatedCount)
                .build();
    }

    // ================== Waiver (สละสิทธิ์) Methods ==================

    /**
     * ดึงรายการขอสละสิทธิ์ของผู้ผ่านคัดเลือก
     */
    public List<WaiverListResponse> getWaivers(Integer projectId, Long applicationId) {
        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        // ดึงรายการขอสละสิทธิ์
        List<GrantWithdrawalJpa> withdrawals = withdrawalRepository.findByGrantApplication_Id(applicationId);

        List<WaiverListResponse> result = new ArrayList<>();
        int rowNumber = 1;
        for (GrantWithdrawalJpa withdrawal : withdrawals) {
            WithdrawalStatus status = withdrawal.getStatus();
            String statusColor = WaiverDto.getWithdrawalStatusColor(status);

            result.add(WaiverListResponse.builder()
                    .waiverId(withdrawal.getId())
                    .rowNumber(rowNumber++)
                    .documentName("ขอสละสิทธิ์")
                    .submittedAt(withdrawal.getCreatedAt())
                    .status(new Language(status.name(), status.getDescription()))
                    .statusColor(statusColor)
                    .reviewerName(withdrawal.getApprovedBy() != null ?
                            withdrawal.getApprovedBy().getDisplayName() : null)
                    .reviewedAt(withdrawal.getApprovedAt())
                    .canAction(status.canAction())
                    .build());
        }

        return result;
    }

    /**
     * ดึงรายละเอียดขอสละสิทธิ์สำหรับตรวจสอบ (Modal)
     */
    public WaiverDetailResponse getWaiverDetail(Integer projectId, Long applicationId, Long waiverId) {
        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        // ดึงข้อมูลขอสละสิทธิ์
        GrantWithdrawalJpa withdrawal = withdrawalRepository.findByIdAndGrantApplicationId(waiverId, applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.withdrawal.notfound", waiverId));

        WithdrawalStatus status = withdrawal.getStatus();
        String statusColor = WaiverDto.getWithdrawalStatusColor(status);

        return WaiverDetailResponse.builder()
                .waiverId(withdrawal.getId())
                .documentName("ขอสละสิทธิ์")
                .status(new Language(status.name(), status.getDescription()))
                .statusColor(statusColor)
                .confirmWithdrawal(true) // เมื่อมี record แสดงว่ายืนยันการสละสิทธิ์แล้ว
                .reason(withdrawal.getReason())
                .submittedAt(withdrawal.getCreatedAt())
                .reviewerName(withdrawal.getApprovedBy() != null ?
                        withdrawal.getApprovedBy().getDisplayName() : null)
                .reviewedAt(withdrawal.getApprovedAt())
                .canAction(status.canAction())
                .build();
    }

    /**
     * ตรวจสอบและอนุมัติหรือปฏิเสธการขอสละสิทธิ์
     */
    @Transactional
    public WaiverReviewResponse reviewWaiver(
            Integer projectId,
            Long applicationId,
            Long waiverId,
            WaiverReviewRequest request) {

        // Validate request
        if (request.getDecision() == null || request.getDecision().isBlank()) {
            throw new BaseBadRequestException("error.waiver.decision.required");
        }

        // ตรวจสอบว่าโครงการมีอยู่
        if (!projectRepository.existsById(projectId)) {
            throw new BaseNotFoundException("error.project.notfound", projectId);
        }

        // ดึงข้อมูล application
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // ตรวจสอบว่า application อยู่ในโครงการที่ระบุ
        if (!application.getProject().getId().equals(projectId)) {
            throw new BaseNotFoundException("error.application.notfound.in.project", applicationId, projectId);
        }

        // ดึงข้อมูลขอสละสิทธิ์
        GrantWithdrawalJpa withdrawal = withdrawalRepository.findByIdAndGrantApplicationId(waiverId, applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.withdrawal.notfound", waiverId));

        // ตรวจสอบว่าสถานะเป็น PENDING_REVIEW
        if (withdrawal.getStatus() != WithdrawalStatus.PENDING_REVIEW) {
            throw new BaseBadRequestException("error.waiver.already.reviewed");
        }

        WithdrawalStatus newStatus;
        if ("APPROVED".equals(request.getDecision())) {
            newStatus = WithdrawalStatus.CONFIRM_WITHDRAWAL;
            // อัพเดท application status เป็น SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL
            application.setSubmitDocumentStatusAndUpdate(ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL);
        } else if ("REJECTED".equals(request.getDecision())) {
            newStatus = WithdrawalStatus.CANCELLED;
        } else {
            throw new BaseBadRequestException("error.waiver.invalid.decision");
        }

        // อัพเดทสถานะ withdrawal
        withdrawal.setStatus(newStatus);
        withdrawal.setApprovedAt(java.time.LocalDateTime.now());
        withdrawal.setUpdatedAt(java.time.LocalDateTime.now());
        // Note: approvedBy should be set from security context in production

        withdrawalRepository.save(withdrawal);
        applicationRepository.save(application);

        // อัพเดท ContractStatus ของโครงการ (ถ้าอนุมัติการสละสิทธิ์)
        if ("APPROVED".equals(request.getDecision())) {
            projectManagementService.updateContractStatus(projectId);
        }

        String statusColor = WaiverDto.getWithdrawalStatusColor(newStatus);

        log.info("Reviewed waiver {} for application {} with decision: {}", waiverId, applicationId, request.getDecision());

        return WaiverReviewResponse.builder()
                .success(true)
                .message("บันทึกผลการตรวจสอบเรียบร้อย")
                .newStatus(new Language(newStatus.name(), newStatus.getDescription()))
                .newStatusColor(statusColor)
                .build();
    }

    // ================== Update Submit Document Status Methods ==================

    /**
     * อัพเดท SubmitDocumentStatus ของผู้ขอทุน
     * คำนวณจาก DocumentStatus ของเอกสารทั้งหมด (ApplicationStepTracking + DisbursementPlan)
     *
     * Logic:
     * - รอเอกสาร: ยังไม่ได้อัพโหลดเอกสาร
     * - รอตรวจสอบ: มีอย่างน้อย 1 เอกสารเป็น "รอตรวจสอบ"
     * - ส่งกลับแก้ไข: มีอย่างน้อย 1 เอกสารเป็น "ส่งกลับแก้ไข"
     * - ผ่านการตรวจสอบ: ทุกเอกสารเป็น "เอกสารครบถ้วน"
     *
     * @param applicationId รหัสใบสมัคร
     */
    @Transactional
    public void updateSubmitDocumentStatus(Long applicationId) {
        GrantApplicationJpa application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BaseNotFoundException("error.application.notfound", applicationId));

        // รวบรวม DocumentStatus ทั้งหมด
        java.util.List<DocumentStatus> allDocumentStatuses = new java.util.ArrayList<>();

        // 1. จาก ApplicationStepTracking
        if (application.getApplicationStepTrackings() != null) {
            for (ApplicationStepTrackingJpa tracking : application.getApplicationStepTrackings()) {
                allDocumentStatuses.add(tracking.getStatus());
            }
        }

        // 2. จาก DisbursementPlan
        GrantDisbursementPlanJpa disbursementPlan = disbursementPlanRepository
                .findByGrantApplicationId(applicationId)
                .orElse(null);
        if (disbursementPlan != null && disbursementPlan.getStatus() != null) {
            allDocumentStatuses.add(disbursementPlan.getStatus());
        }

        // คำนวณ SubmitDocumentStatus ใหม่
        ApplicationStatus.SubmitDocumentStatus newStatus = ApplicationStatus.SubmitDocumentStatus
                .calculateFromDocumentStatuses(allDocumentStatuses, application.getSubmitDocumentStatus());

        // อัพเดท SubmitDocumentStatus
        application.setSubmitDocumentStatusAndUpdate(newStatus);
        applicationRepository.save(application);

        // อัพเดท ContractStatus ของโครงการ
        if (application.getProject() != null) {
            projectManagementService.updateContractStatus(application.getProject().getId());
        }

        log.info("Updated SubmitDocumentStatus for application {} to {}", applicationId, newStatus);
    }
}
