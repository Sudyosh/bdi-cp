package th.or.bdi.fund.service.disbursement;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantDisbursementInstallmentJpa;
import th.or.bdi.fund.entity.GrantDisbursementPlanJpa;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ActionOption;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ApplicantInfo;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.BankAccountInfo;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementFullDetailResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementListResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewDetailResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewPageResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewRequest;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementStatusCountResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DocumentInfo;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DocumentReviewRequest;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DocumentReviewResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ExNumberRequest;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ExNumberResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ExpenseCategoryDetail;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ExpenseSubCategoryDetail;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ReceiptInfoResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ReviewHistoryItem;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisbursementListService {

    private final GrantApplicationRepository grantApplicationRepository;

    /**
     * ค้นหารายการเบิกเงินสนับสนุน
     * คำนวณ DisbursementStatus แบบ real-time
     */
    public Page<DisbursementListResponse> searchDisbursements(
            String keyword,
            ApplicationStatus.DisbursementStatus status,
            Pageable pageable) {

        // ดึง applications ที่อยู่ใน phase เบิกเงิน (CONTRACT_COMPLETED)
        List<GrantApplicationJpa> applications = grantApplicationRepository.findAll().stream()
                .filter(app -> !app.isDeleted())
                .filter(app -> app.getSubmitDocumentStatus() == ApplicationStatus.SubmitDocumentStatus.CONTRACT_COMPLETED
                        || app.getDisbursementStatus() != null)
                .filter(app -> {
                    if (keyword == null || keyword.isBlank()) {
                        return true;
                    }
                    String search = keyword.toLowerCase();
                    boolean matchCode = app.getApplicationCode() != null
                            && app.getApplicationCode().toLowerCase().contains(search);
                    boolean matchProject = app.getProject() != null
                            && app.getProject().getProjectFullName() != null
                            && app.getProject().getProjectFullName().toLowerCase().contains(search);
                    return matchCode || matchProject;
                })
                .peek(app -> {
                    // คำนวณ DisbursementStatus real-time
                    calculateAndSetDisbursementStatus(app);
                })
                .filter(app -> {
                    if (status == null) {
                        return true;
                    }
                    return app.getDisbursementStatus() == status;
                })
                .toList();

        // สร้าง response list
        AtomicLong rowNumber = new AtomicLong(pageable.getOffset() + 1);
        List<DisbursementListResponse> responses = applications.stream()
                .skip(pageable.getOffset())
                .limit(pageable.getPageSize())
                .map(app -> mapToResponse(app, rowNumber.getAndIncrement()))
                .toList();

        return new PageImpl<>(responses, pageable, applications.size());
    }

    /**
     * คำนวณและ set DisbursementStatus แบบ real-time
     */
    private void calculateAndSetDisbursementStatus(GrantApplicationJpa application) {
        // TODO: ดึง DocumentStatus จากเอกสารในงวดเบิกเงินจริง
        // ตอนนี้ใช้ logic พื้นฐาน - ในอนาคตควรดึงจาก disbursement documents
        java.util.List<th.or.bdi.fund.domain.valueobject.DocumentStatus> allDocumentStatuses = new java.util.ArrayList<>();

        // ตรวจสอบว่ามี EX Number หรือไม่
        // TODO: ตรวจสอบจาก installment จริง
        boolean hasExNumber = false;

        // คำนวณ DisbursementStatus ใหม่
        ApplicationStatus.DisbursementStatus calculatedStatus = ApplicationStatus.DisbursementStatus
                .calculateFromDocumentStatuses(allDocumentStatuses, application.getDisbursementStatus(), hasExNumber);

        // Set ค่าใหม่ (ไม่บันทึก database - แค่แสดงผล)
        application.setDisbursementStatus(calculatedStatus);
    }

    /**
     * นับจำนวนการเบิกเงินตามสถานะ
     * คำนวณ DisbursementStatus แบบ real-time
     */
    public List<DisbursementStatusCountResponse> getStatusCounts() {
        // ดึง applications ที่อยู่ใน phase เบิกเงิน
        List<GrantApplicationJpa> applications = grantApplicationRepository.findAll().stream()
                .filter(app -> !app.isDeleted())
                .filter(app -> app.getSubmitDocumentStatus() == ApplicationStatus.SubmitDocumentStatus.CONTRACT_COMPLETED
                        || app.getDisbursementStatus() != null)
                .toList();

        // คำนวณ DisbursementStatus real-time สำหรับแต่ละคน
        List<ApplicationStatus.DisbursementStatus> calculatedStatuses = applications.stream()
                .map(app -> {
                    calculateAndSetDisbursementStatus(app);
                    return app.getDisbursementStatus();
                })
                .toList();

        long totalCount = calculatedStatuses.size();
        long pendingReviewCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.DisbursementStatus.PENDING_REVIEW)
                .count();
        long pendingExCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.DisbursementStatus.PENDING_EX)
                .count();
        long approvedCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.DisbursementStatus.APPROVED)
                .count();
        long returnedCount = calculatedStatuses.stream()
                .filter(s -> s == ApplicationStatus.DisbursementStatus.RETURNED_FOR_REVISION)
                .count();

        return Arrays.asList(
                DisbursementStatusCountResponse.builder()
                        .label("ทั้งหมด")
                        .value("ALL")
                        .count(totalCount)
                        .color("#364B96")
                        .build(),
                DisbursementStatusCountResponse.builder()
                        .label("รอตรวจสอบ")
                        .value("PENDING_REVIEW")
                        .count(pendingReviewCount)
                        .color("#EC920E")
                        .build(),
                DisbursementStatusCountResponse.builder()
                        .label("ส่งกลับแก้ไข")
                        .value("RETURNED_FOR_REVISION")
                        .count(returnedCount)
                        .color("#FF4A4B")
                        .build(),
                DisbursementStatusCountResponse.builder()
                        .label("รอหมายเลข EX")
                        .value("PENDING_EX")
                        .count(pendingExCount)
                        .color("#364B96")
                        .build(),
                DisbursementStatusCountResponse.builder()
                        .label("อนุมัติ")
                        .value("APPROVED")
                        .count(approvedCount)
                        .color("#63BE00")
                        .build());
    }

    /**
     * ดึงรายละเอียดการเบิกเงินสำหรับตรวจสอบ
     */
    public DisbursementReviewDetailResponse getReviewDetail(Long applicationId, Long installmentId) {
        GrantApplicationJpa application = grantApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบข้อมูลใบสมัคร"));

        // TODO: ดึง disbursement plan และ installment จาก repository
        // ตอนนี้ return mock data ก่อน
        ApplicationStatus.DisbursementStatus status = application.getDisbursementStatus();

        return DisbursementReviewDetailResponse.builder()
                .disbursementPlanId(1L)
                .installmentId(installmentId)
                .applicationCode(application.getApplicationCode())
                .projectName(application.getProject() != null ? application.getProject().getProjectFullName() : null)
                .installment("งวด 1")
                .installmentNumber(1)
                .requestedAmount(null)
                .requestDate(null)
                .status(mapStatusToLanguage(status))
                .statusColor(getStatusColor(status))
                .reviewerComment(null)
                .reviewedAt(null)
                .reviewerName(null)
                .canAction(status == ApplicationStatus.DisbursementStatus.PENDING_REVIEW)
                .build();
    }

    /**
     * ตรวจสอบการเบิกเงิน
     */
    @Transactional
    public DisbursementReviewResponse reviewDisbursement(
            Long applicationId,
            Long installmentId,
            DisbursementReviewRequest request) {

        GrantApplicationJpa application = grantApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบข้อมูลใบสมัคร"));

        ApplicationStatus.DisbursementStatus newStatus;
        switch (request.getAction()) {
            case "APPROVED":
                newStatus = ApplicationStatus.DisbursementStatus.APPROVED;
                break;
            case "PENDING_EX":
                newStatus = ApplicationStatus.DisbursementStatus.PENDING_EX;
                break;
            case "RETURNED_FOR_REVISION":
                newStatus = ApplicationStatus.DisbursementStatus.RETURNED_FOR_REVISION;
                break;
            default:
                throw new IllegalArgumentException("Invalid action: " + request.getAction());
        }

        application.setDisbursementStatusAndUpdate(newStatus);
        grantApplicationRepository.save(application);

        return DisbursementReviewResponse.builder()
                .success(true)
                .message("บันทึกผลการตรวจสอบเรียบร้อย")
                .newStatus(mapStatusToLanguage(newStatus))
                .newStatusColor(getStatusColor(newStatus))
                .build();
    }

    // ===================== Private Helper Methods =====================

    private DisbursementListResponse mapToResponse(GrantApplicationJpa app, long rowNumber) {
        ApplicationStatus.DisbursementStatus status = app.getDisbursementStatus();

        // TODO: ดึงข้อมูล installment จริงจาก disbursement plan
        // ตอนนี้ใช้ mock data
        return DisbursementListResponse.builder()
                .rowNumber(rowNumber)
                .applicationCode(app.getApplicationCode())
                .projectName(app.getProject() != null ? app.getProject().getProjectFullName() : null)
                .installment("งวด 1")
                .installmentNumber(1)
                .amount(null) // TODO: ดึงจาก installment
                .requestDate(null) // TODO: ดึงจาก installment
                .status(mapStatusToLanguage(status))
                .statusColor(getStatusColor(status))
                .canReview(status == ApplicationStatus.DisbursementStatus.PENDING_REVIEW)
                .applicationId(app.getId())
                .disbursementPlanId(null) // TODO: ดึงจาก disbursement plan
                .installmentId(null) // TODO: ดึงจาก installment
                .updatedAt(app.getUpdatedAt())
                .build();
    }

    private Language mapStatusToLanguage(ApplicationStatus.DisbursementStatus status) {
        if (status == null) {
            return null;
        }
        return new Language(status.name(), status.getDescription());
    }

    private String getStatusColor(ApplicationStatus.DisbursementStatus status) {
        if (status == null) {
            return "#A1A1A1";
        }
        return switch (status) {
            case PENDING_REVIEW -> "#EC920E";
            case PENDING_EX -> "#364B96";
            case APPROVED -> "#63BE00";
            case RETURNED_FOR_REVISION -> "#FF4A4B";
        };
    }

    // ===================== NEW Methods for Disbursement Detail Pages =====================

    /**
     * ดึงรายละเอียดการเบิกเงินแบบเต็ม
     */
    public DisbursementFullDetailResponse getFullDetail(Long applicationId, Long installmentId) {
        GrantApplicationJpa application = grantApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบข้อมูลใบสมัคร"));

        ApplicationStatus.DisbursementStatus status = application.getDisbursementStatus();

        // สร้าง applicant info
        ApplicantInfo applicantInfo = ApplicantInfo.builder()
                .userId(application.getUser() != null ? application.getUser().getId() : null)
                .displayName(application.getUser() != null ? application.getUser().getDisplayName() : null)
                .companyId(application.getCompany() != null ? application.getCompany().getId() : null)
                .companyNameTh(application.getCompany() != null ? application.getCompany().getCompanyNameTh() : null)
                .companyNameEn(application.getCompany() != null ? application.getCompany().getCompanyName() : null)
                .email(application.getUser() != null ? application.getUser().getUserEmail() : null)
                .phoneNumber(null) // BDIUserJpa ไม่มี field phoneNumber
                .build();

        // TODO: ดึงข้อมูล expense categories จริงจาก disbursement plan
        List<ExpenseCategoryDetail> expenseCategories = Arrays.asList(
                ExpenseCategoryDetail.builder()
                        .expenseCategoryId(1L)
                        .categoryName("1. ค่าจ้างแรงงานในกระบวนการผลิต")
                        .subCategories(Arrays.asList(
                                ExpenseSubCategoryDetail.builder()
                                        .subCategoryId(1L)
                                        .itemName("ค่าจ้างผู้เชี่ยวชาญ")
                                        .amount(null)
                                        .remark(null)
                                        .build()))
                        .totalAmount(null)
                        .build());

        // TODO: ดึงข้อมูล bank account จริงจาก application
        BankAccountInfo bankAccountInfo = BankAccountInfo.builder()
                .bankAccountId(null)
                .bankName(null)
                .branchName(null)
                .accountNumber(null)
                .accountName(null)
                .accountType(null)
                .build();

        // TODO: ดึงข้อมูล documents จริงจาก disbursement plan
        List<DocumentInfo> documents = Arrays.asList();

        return DisbursementFullDetailResponse.builder()
                .applicationId(application.getId())
                .disbursementPlanId(null) // TODO: ดึงจาก disbursement plan
                .installmentId(installmentId)
                .applicationCode(application.getApplicationCode())
                .projectName(application.getProject() != null ? application.getProject().getProjectFullName() : null)
                .installment("งวด 1") // TODO: ดึงจาก installment
                .installmentNumber(1) // TODO: ดึงจาก installment
                .requestedAmount(null) // TODO: ดึงจาก installment
                .requestDate(null) // TODO: ดึงจาก installment
                .status(mapStatusToLanguage(status))
                .statusColor(getStatusColor(status))
                .applicantInfo(applicantInfo)
                .expenseCategories(expenseCategories)
                .bankAccountInfo(bankAccountInfo)
                .documents(documents)
                .reviewerComment(null)
                .reviewedAt(null)
                .reviewerName(null)
                .canAction(status == ApplicationStatus.DisbursementStatus.PENDING_REVIEW)
                .updatedAt(application.getUpdatedAt())
                .build();
    }

    /**
     * ดึงข้อมูลหน้าตรวจสอบการเบิกเงิน
     */
    public DisbursementReviewPageResponse getReviewPage(Long applicationId, Long installmentId) {
        DisbursementFullDetailResponse detail = getFullDetail(applicationId, installmentId);

        // TODO: ดึงประวัติการตรวจสอบจริงจาก database
        List<ReviewHistoryItem> reviewHistory = Arrays.asList(
                ReviewHistoryItem.builder()
                        .historyId(1L)
                        .status(detail.getStatus())
                        .statusColor(detail.getStatusColor())
                        .comment("ส่งเอกสารเบิกเงิน")
                        .actionBy(detail.getApplicantInfo() != null ? detail.getApplicantInfo().getDisplayName() : null)
                        .actionAt(detail.getUpdatedAt())
                        .build());

        // สร้าง available actions
        List<ActionOption> availableActions = Arrays.asList(
                ActionOption.builder()
                        .value("APPROVED")
                        .label("อนุมัติ")
                        .color("#63BE00")
                        .requireComment(false)
                        .build(),
                ActionOption.builder()
                        .value("PENDING_EX")
                        .label("รอหมายเลข EX")
                        .color("#364B96")
                        .requireComment(false)
                        .build(),
                ActionOption.builder()
                        .value("RETURNED_FOR_REVISION")
                        .label("ส่งกลับแก้ไข")
                        .color("#FF4A4B")
                        .requireComment(true)
                        .build());

        return DisbursementReviewPageResponse.builder()
                .detail(detail)
                .reviewHistory(reviewHistory)
                .availableActions(availableActions)
                .build();
    }

    /**
     * ตรวจสอบเอกสารรายชิ้น
     */
    @Transactional
    public DocumentReviewResponse reviewDocument(
            Long applicationId,
            Long installmentId,
            Long documentId,
            DocumentReviewRequest request) {

        // TODO: ดึง document จาก repository และ update status
        // ตอนนี้ return mock data ก่อน

        Language newStatus;
        String newStatusColor;
        if ("APPROVED".equals(request.getAction())) {
            newStatus = new Language("APPROVED", "อนุมัติ");
            newStatusColor = "#63BE00";
        } else {
            newStatus = new Language("REJECTED", "ปฏิเสธ");
            newStatusColor = "#FF4A4B";
        }

        // อัพเดท DisbursementStatus ของ application
        updateDisbursementStatus(applicationId);

        return DocumentReviewResponse.builder()
                .success(true)
                .message("บันทึกผลการตรวจสอบเอกสารเรียบร้อย")
                .documentId(documentId)
                .newStatus(newStatus)
                .newStatusColor(newStatusColor)
                .build();
    }

    /**
     * บันทึกหมายเลข EX
     */
    @Transactional
    public ExNumberResponse saveExNumber(
            Long applicationId,
            Long installmentId,
            ExNumberRequest request) {

        GrantApplicationJpa application = grantApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบข้อมูลใบสมัคร"));

        // อัพเดทสถานะเป็น APPROVED
        application.setDisbursementStatusAndUpdate(ApplicationStatus.DisbursementStatus.APPROVED);
        grantApplicationRepository.save(application);

        // TODO: บันทึก EX number ลง installment

        return ExNumberResponse.builder()
                .success(true)
                .message("บันทึกหมายเลข EX เรียบร้อย")
                .exNumber(request.getExNumber())
                .newStatus(mapStatusToLanguage(ApplicationStatus.DisbursementStatus.APPROVED))
                .newStatusColor(getStatusColor(ApplicationStatus.DisbursementStatus.APPROVED))
                .build();
    }

    /**
     * ดึงข้อมูลใบเสร็จ
     */
    public ReceiptInfoResponse getReceiptInfo(Long applicationId, Long installmentId) {
        GrantApplicationJpa application = grantApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบข้อมูลใบสมัคร"));

        ApplicationStatus.DisbursementStatus status = application.getDisbursementStatus();

        // TODO: ดึงข้อมูล bank account จริงจาก application
        BankAccountInfo bankAccountInfo = BankAccountInfo.builder()
                .bankAccountId(null)
                .bankName(null)
                .branchName(null)
                .accountNumber(null)
                .accountName(null)
                .accountType(null)
                .build();

        return ReceiptInfoResponse.builder()
                .applicationId(application.getId())
                .installmentId(installmentId)
                .applicationCode(application.getApplicationCode())
                .projectName(application.getProject() != null ? application.getProject().getProjectFullName() : null)
                .installment("งวด 1") // TODO: ดึงจาก installment
                .installmentNumber(1) // TODO: ดึงจาก installment
                .approvedAmount(null) // TODO: ดึงจาก installment
                .exNumber(null) // TODO: ดึงจาก installment
                .approvalDate(null) // TODO: ดึงจาก installment
                .bankAccountInfo(bankAccountInfo)
                .status(mapStatusToLanguage(status))
                .statusColor(getStatusColor(status))
                .receiptUrl(null) // TODO: generate receipt URL
                .build();
    }

    // ===================== Update DisbursementStatus Methods =====================

    /**
     * อัพเดท DisbursementStatus ของ application
     * คำนวณจาก DocumentStatus ของเอกสารในงวดเบิกเงิน
     *
     * Logic:
     * - รอตรวจสอบ: ทุกเอกสารเป็น "รอตรวจสอบ"
     * - ส่งกลับแก้ไข: มีอย่างน้อย 1 เอกสารเป็น "ส่งกลับแก้ไข"
     * - รอหมายเลข EX: ทุกเอกสารเป็น "เอกสารครบถ้วน"
     * - อนุมัติ: เมื่อกรอก EX แล้ว
     *
     * @param applicationId รหัสใบสมัคร
     */
    @Transactional
    public void updateDisbursementStatus(Long applicationId) {
        GrantApplicationJpa application = grantApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("ไม่พบข้อมูลใบสมัคร"));

        // รวบรวม DocumentStatus ทั้งหมดจากเอกสารในงวดเบิกเงิน
        java.util.List<th.or.bdi.fund.domain.valueobject.DocumentStatus> allDocumentStatuses = new java.util.ArrayList<>();

        // TODO: ดึง DocumentStatus จากเอกสารในงวดเบิกเงินจริง
        // ตอนนี้ใช้ mock data - ในอนาคตควรดึงจาก disbursement documents
        // allDocumentStatuses.add(...);

        // ตรวจสอบว่ามี EX Number หรือไม่
        // TODO: ตรวจสอบจาก installment จริง
        boolean hasExNumber = false;

        // คำนวณ DisbursementStatus ใหม่
        ApplicationStatus.DisbursementStatus newStatus = ApplicationStatus.DisbursementStatus
                .calculateFromDocumentStatuses(allDocumentStatuses, application.getDisbursementStatus(), hasExNumber);

        // อัพเดท DisbursementStatus
        application.setDisbursementStatusAndUpdate(newStatus);
        grantApplicationRepository.save(application);
    }

}
