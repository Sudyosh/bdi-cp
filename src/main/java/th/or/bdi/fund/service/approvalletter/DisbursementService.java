package th.or.bdi.fund.service.approvalletter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.DocumentStatus;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantDisbursementDynamicAnswerJpa;
import th.or.bdi.fund.entity.GrantDisbursementInstallmentJpa;
import th.or.bdi.fund.entity.GrantDisbursementPlanJpa;
import th.or.bdi.fund.entity.GrantDisbursementSubCategoryJpa;
import th.or.bdi.fund.entity.ProjectDynamicFieldJpa;
import th.or.bdi.fund.entity.ProjectMapExpenseCategoryJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.FileUploadJobRepository;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.GrantDisbursementPlanRepository;
import th.or.bdi.fund.repository.ProjectDynamicFieldRepository;
import th.or.bdi.fund.repository.ProjectMapExpenseCategoryRepository;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DisbursementCategory;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DisbursementRevisionResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DynamicFieldAnswerRequest;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.InstallmentDisbursement;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.Step1;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.Step2;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubDisbursementCategory;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubmitDisbursementRequest;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubmitDisbursementResponse;
import th.or.bdi.fund.service.approvalletter.mapper.ProjectApproveResultMapper;
import th.or.bdi.fund.service.grantapplication.ApplicationManagementService;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;
import th.or.bdi.fund.service.grantapplication.mapper.GrantApplicationMapper;
import th.or.bdi.fund.service.project.ProjectManagementService;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisbursementService {

        private final GrantApplicationRepository grantApplicationRepo;
        private final ApplicationManagementService applicationManagementService;
        private final GrantDisbursementPlanRepository grantDisbursementRequestRepo;
        private final ProjectMapExpenseCategoryRepository projectMapExpenseCategoryRepo;
        private final ProjectDynamicFieldRepository projectDynamicFieldRepo;
        private final FileUploadJobRepository fileUploadJobRepository;
        private final ProjectManagementService projectManagementService;

        public Page<GrantApplicationResponse> getListOfSelectedScholarshipProjects(Long userId, Pageable pageable) {
                Page<GrantApplicationJpa> grants = grantApplicationRepo
                                .findByUserIdAndApprovalDocumentNotNullAndComfirmApproveIsTrue(userId,
                                                pageable);
                return grants.map(g -> {
                        Language projectGrantName = applicationManagementService.getProjectGrantName(g);
                        return GrantApplicationMapper.mapToResponseWithMaskSubmitDocumentStatus(g, projectGrantName);
                });
        }

        public SubmitDisbursementResponse getDisbursement(Long userId, Long applicationId) {
                GrantDisbursementPlanJpa disbursementRequest = grantDisbursementRequestRepo
                                .findByGrantApplicationId(applicationId)
                                .orElseThrow(() -> new BaseNotFoundException("error.disbursement.notfound",
                                                applicationId));

                return ProjectApproveResultMapper.mapToSubmitDisbursementResponse(disbursementRequest);
        }

        public DisbursementRevisionResponse getDisbursementRevision(Long userId, Long applicationId) {
                GrantDisbursementPlanJpa disbursementRequest = grantDisbursementRequestRepo
                                .findByGrantApplicationId(applicationId)
                                .orElseThrow(() -> new BaseNotFoundException("error.disbursement.notfound",
                                                applicationId));

                boolean isAvailableForRevisionDisbursement = isAvailableForRevisionDisbursement(disbursementRequest);
                boolean isAvailableForRevisionDocument = isAvailableForRevisionDocument(disbursementRequest);
                String step = isAvailableForRevisionDisbursement && isAvailableForRevisionDocument ? "BOTH"
                                : isAvailableForRevisionDisbursement ? "STEP1"
                                                : isAvailableForRevisionDocument ? "STEP2" : null;

                return ProjectApproveResultMapper.mapToDisbursementRevisionResponse(step, disbursementRequest);
        }

        @Transactional
        public void submmitDisbursementDocument(Long userId, Long applicationId, SubmitDisbursementRequest request) {

                GrantApplicationJpa grantApplication = grantApplicationRepo.findByIdAndUserId(applicationId, userId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.application.notfound_by_id_and_user",
                                                applicationId, userId));

                validateGrantApplicationAvailability(grantApplication);

                GrantDisbursementPlanJpa disbursementPlan = grantDisbursementRequestRepo
                                .findByGrantApplicationId(applicationId)
                                .orElseGet(() -> GrantDisbursementPlanJpa.of(grantApplication));
                if (request.getStep1() != null) {
                        List<InstallmentDisbursement> installmentRequests = extractInstallments(request.getStep1());

                        if (installmentRequests.isEmpty() && !request.isDraft()) {
                                throw new BaseBadRequestException("error.disbursement.installment.required");
                        }

                        disbursementPlan.clearInstallments();
                        List<GrantDisbursementInstallmentJpa> installmentEntities = installmentRequests.stream()
                                        .map(installment -> toInstallmentEntity(installment, grantApplication))
                                        .collect(Collectors.toList());

                        // เช็คว่ายอดรวมของแต่ละหมวดจากทุกงวดไม่เกิน maxSupportAmount
                        validateTotalAmountPerCategory(installmentEntities);

                        installmentEntities.forEach(disbursementPlan::addInstallment);

                        disbursementPlan.submitDisbursement(request.isDraft());

                }

                if (request.getStep2() != null) {
                        List<DynamicFieldAnswerRequest> dynamicFieldAnswers = extractDynamicFieldAnswers(
                                        request.getStep2());
                        if (dynamicFieldAnswers.isEmpty() && !request.isDraft()) {
                                throw new BaseBadRequestException("error.disbursement.dynamic_field.required");
                        }

                        // อัพเดทหรือเพิ่ม dynamic answers แทนการลบแล้วสร้างใหม่
                        updateOrAddDynamicAnswers(disbursementPlan, dynamicFieldAnswers, grantApplication);

                }

                if (!request.isDraft()) {
                        grantApplication.setSubmitDocumentStatusAndUpdate(
                                        ApplicationStatus.SubmitDocumentStatus.SUBMIT_DOCUMENT_PENDING_REVIEW);

                        // อัพเดท ContractStatus ของโครงการ
                        if (grantApplication.getProject() != null) {
                                projectManagementService.updateContractStatus(grantApplication.getProject().getId());
                        }
                }

                grantDisbursementRequestRepo.save(disbursementPlan);
        }

        private boolean isAvailableForRevisionDisbursement(GrantDisbursementPlanJpa disbursementPlan) {
                return disbursementPlan.getStatus() == DocumentStatus.DRAFT
                                || disbursementPlan.getStatus() == DocumentStatus.PENDING_DOCUMENT
                                || disbursementPlan.getStatus() == DocumentStatus.RETURNED_FOR_REVISION
                                || disbursementPlan.getStatus() == DocumentStatus.INCONSISTENT_ATTRIBUTES;
        }

        private boolean isAvailableForRevisionDocument(GrantDisbursementPlanJpa disbursementPlan) {
                return disbursementPlan.getDynamicAnswers().stream()
                                .anyMatch(answer -> answer.getStatus() == DocumentStatus.DRAFT
                                                || answer.getStatus() == DocumentStatus.PENDING_DOCUMENT
                                                || answer.getStatus() == DocumentStatus.RETURNED_FOR_REVISION
                                                || answer.getStatus() == DocumentStatus.INCONSISTENT_ATTRIBUTES);
        }

        private List<InstallmentDisbursement> extractInstallments(Step1 step1) {
                return step1 == null || step1.getInstallmentDisbursements() == null
                                ? Collections.emptyList()
                                : step1.getInstallmentDisbursements();
        }

        private List<DynamicFieldAnswerRequest> extractDynamicFieldAnswers(Step2 step2) {
                return step2 == null || step2.getDynamicFieldAnswers() == null
                                ? Collections.emptyList()
                                : step2.getDynamicFieldAnswers();
        }

        private GrantDisbursementInstallmentJpa toInstallmentEntity(InstallmentDisbursement installment,
                        GrantApplicationJpa grantApplication) {
                if (installment.getDisbursementCategories() == null
                                || installment.getDisbursementCategories().isEmpty()) {
                        throw new BaseBadRequestException("error.disbursement.category.required");
                }

                if (installment.getDeliverDate() == null) {
                        throw new BaseBadRequestException("error.disbursement.installment.deliver_date.required");
                }

                List<ProjectMapExpenseCategoryJpa> expenseCategories = projectMapExpenseCategoryRepo
                                .findByIdIn(installment.getDisbursementCategories().stream()
                                                .map((i) -> i.getDisbursementId())
                                                .collect(Collectors.toList()));

                if (expenseCategories.size() != installment.getDisbursementCategories().size()) {
                        throw new BaseNotFoundException("error.project_map_expense_category.notfound",
                                        installment.getDisbursementCategories().stream()
                                                        .map(DisbursementCategory::getDisbursementId)
                                                        .collect(Collectors.toList()));
                }

                if (!expenseCategories.stream()
                                .allMatch(category -> category.getProject().getId()
                                                .equals(grantApplication.getProject().getId()))) {
                        throw new BaseBadRequestException("error.disbursement.category.project_mismatch",
                                        expenseCategories.stream()
                                                        .map(ProjectMapExpenseCategoryJpa::getId)
                                                        .collect(Collectors.toList()),
                                        grantApplication.getProject().getId());
                }

                // สร้าง Map เพื่อ map category ID กับ expenseCategory object
                Map<Long, ProjectMapExpenseCategoryJpa> categoryMap = expenseCategories.stream()
                                .collect(Collectors.toMap(ProjectMapExpenseCategoryJpa::getId, cat -> cat));

                BigDecimal totalSupportAmount = BigDecimal.ZERO;
                List<GrantDisbursementSubCategoryJpa> allSubCategories = new ArrayList<>();

                // วน loop แต่ละ category ใน request
                for (DisbursementCategory disburstmentCategory : installment.getDisbursementCategories()) {
                        ProjectMapExpenseCategoryJpa expenseCategory = categoryMap
                                        .get(disburstmentCategory.getDisbursementId());
                        if (expenseCategory == null) {
                                throw new BaseNotFoundException("error.project_map_expense_category.notfound",
                                                disburstmentCategory.getDisbursementId());
                        }

                        List<SubDisbursementCategory> subCategories = Optional
                                        .ofNullable(disburstmentCategory.getSubDisbursements())
                                        .orElse(Collections.emptyList());

                        // คำนวณยอดรวมของ subCategories ใน category นี้
                        BigDecimal categoryTotalAmount = subCategories.stream()
                                        .map(this::toPositiveAmount)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        // เช็คว่ายอดรวมของ category นี้ไม่เกิน maxSupportAmount
                        if (categoryTotalAmount.compareTo(expenseCategory.getMaxSupportAmount()) > 0) {
                                throw new BaseBadRequestException("error.disbursement.category.amount_exceeded",
                                                expenseCategory.getCategory().getName(),
                                                expenseCategory.getMaxSupportAmount(),
                                                categoryTotalAmount);
                        }

                        // สร้าง subCategories และผูกกับ expenseCategory
                        List<GrantDisbursementSubCategoryJpa> categorySubCategories = subCategories.stream()
                                        .map(subCat -> toSubCategoryEntity(subCat, expenseCategory))
                                        .collect(Collectors.toList());

                        allSubCategories.addAll(categorySubCategories);
                        totalSupportAmount = totalSupportAmount.add(categoryTotalAmount);
                }

                GrantDisbursementInstallmentJpa installmentJpa = GrantDisbursementInstallmentJpa.builder()
                                .deliverDate(installment.getDeliverDate())
                                .totalSupportAmount(totalSupportAmount)
                                .build();

                // เพิ่ม subCategories ทั้งหมดเข้าไปใน installment
                allSubCategories.forEach(installmentJpa::addSubCategory);

                return installmentJpa;
        }

        /**
         * อัพเดทหรือเพิ่ม dynamic answers
         * ถ้ามี answer อยู่แล้วสำหรับ field นั้น ให้อัพเดท
         * ถ้ายังไม่มี ให้สร้างใหม่
         */
        private void updateOrAddDynamicAnswers(GrantDisbursementPlanJpa disbursementPlan,
                        List<DynamicFieldAnswerRequest> dynamicFieldAnswers,
                        GrantApplicationJpa grantApplication) {
                // สร้าง Map เพื่อหา answer ที่มีอยู่แล้วตาม fieldId
                Map<Long, GrantDisbursementDynamicAnswerJpa> existingAnswersMap = disbursementPlan
                                .getDynamicAnswers().stream()
                                .collect(Collectors.toMap(
                                                answer -> answer.getField().getId(),
                                                answer -> answer));

                // อัพเดทหรือเพิ่ม answers ใหม่
                for (DynamicFieldAnswerRequest answerRequest : dynamicFieldAnswers) {
                        GrantDisbursementDynamicAnswerJpa existingAnswer = existingAnswersMap
                                        .get(answerRequest.getFieldId());

                        if (existingAnswer != null) {
                                // อัพเดท answer ที่มีอยู่แล้ว
                                updateDynamicAnswer(existingAnswer, answerRequest, grantApplication);
                                existingAnswer.changeToPendingReview();
                        } else {
                                // สร้าง answer ใหม่
                                GrantDisbursementDynamicAnswerJpa newAnswer = toDynamicAnswerEntity(answerRequest,
                                                grantApplication);

                                newAnswer.changeToPendingReview();
                                disbursementPlan.addDynamicAnswer(newAnswer);
                        }
                }
        }

        /**
         * อัพเดท dynamic answer ที่มีอยู่แล้ว
         */
        private void updateDynamicAnswer(GrantDisbursementDynamicAnswerJpa existingAnswer,
                        DynamicFieldAnswerRequest answerRequest, GrantApplicationJpa grantApplication) {
                if (answerRequest.getAnswerFileId() == null) {
                        throw new BaseBadRequestException("error.dynamic_form.answer_file_id.required");
                }

                FileUploadJobJpa answerFile = fileUploadJobRepository.findById(answerRequest.getAnswerFileId())
                                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound",
                                                answerRequest.getAnswerFileId()));

                answerFile.markAsUsed();

                // อัพเดทเฉพาะ answerFile (ไม่ต้องอัพเดท field เพราะเป็น unique constraint)
                existingAnswer.setAnswerFile(answerFile);
        }

        private GrantDisbursementDynamicAnswerJpa toDynamicAnswerEntity(DynamicFieldAnswerRequest answerRequest,
                        GrantApplicationJpa grantApplication) {
                if (answerRequest.getFieldId() == null) {
                        throw new BaseBadRequestException("error.dynamic_form.field_id.required");
                }

                ProjectDynamicFieldJpa field = projectDynamicFieldRepo.findById(answerRequest.getFieldId())
                                .orElseThrow(
                                                () -> new BaseNotFoundException("error.dynamic_form.notfound",
                                                                answerRequest.getFieldId()));

                if (!field.getProject().getId().equals(grantApplication.getProject().getId())) {
                        throw new BaseBadRequestException("error.disbursement.dynamic_field.project_mismatch",
                                        field.getId(),
                                        grantApplication.getProject().getId());
                }

                FileUploadJobJpa answerFile = fileUploadJobRepository.findById(answerRequest.getAnswerFileId())
                                .orElseThrow(() -> new BaseNotFoundException("error.file.notfound",
                                                answerRequest.getAnswerFileId()));

                answerFile.markAsUsed();

                return GrantDisbursementDynamicAnswerJpa.builder()
                                .field(field)
                                .answerFile(answerFile)
                                .build();
        }

        private GrantDisbursementSubCategoryJpa toSubCategoryEntity(SubDisbursementCategory subCategory,
                        ProjectMapExpenseCategoryJpa expenseCategory) {
                return GrantDisbursementSubCategoryJpa.builder()
                                .expenseCategory(expenseCategory)
                                .subCategoryName(subCategory.getSubCategoryName())
                                .supportAmount(toPositiveAmount(subCategory))
                                .build();
        }

        private BigDecimal toPositiveAmount(SubDisbursementCategory subCategory) {
                double amount = subCategory.getSupportAmount();
                if (amount < 0) {
                        throw new BaseBadRequestException("error.disbursement.category.support_amount.negative",
                                        subCategory.getSubCategoryName());
                }
                return BigDecimal.valueOf(amount);
        }

        private void validateGrantApplicationAvailability(GrantApplicationJpa grantApplication) {
                // เช็คว่าได้อนุมัติเอกสารแจ้งผลแล้วหรือไม่
                if (grantApplication.getApprovalDocument() == null
                                || !Boolean.TRUE.equals(grantApplication.getConfirmApproveDocument())) {
                        throw new BaseBadRequestException("error.disbursement.grant_application.not_ready");
                }
        }

        /**
         * ตรวจสอบว่ายอดรวมของแต่ละหมวดค่าใช้จ่ายจากทุกงวดไม่เกิน maxSupportAmount
         * ถ้ามีหลายงวดที่ขอเบิกในหมวดเดียวกัน ให้รวมยอดทั้งหมดและเช็คว่าไม่เกิน
         * maxSupportAmount
         */
        private void validateTotalAmountPerCategory(List<GrantDisbursementInstallmentJpa> installments) {
                if (installments == null || installments.isEmpty()) {
                        return;
                }

                // เก็บ Map ของ category ID กับ category object และยอดรวม
                Map<Long, ProjectMapExpenseCategoryJpa> categoryMap = new java.util.HashMap<>();
                Map<Long, BigDecimal> totalAmountByCategoryId = new java.util.HashMap<>();

                // วน loop ทุก installment และทุก expenseCategory ใน installment
                for (GrantDisbursementInstallmentJpa installment : installments) {
                        for (ProjectMapExpenseCategoryJpa expenseCategory : installment.getExpenseCategories()) {
                                Long categoryId = expenseCategory.getId();

                                // เก็บ category object
                                categoryMap.putIfAbsent(categoryId, expenseCategory);

                                // รวมยอดจาก subCategories ของ category นี้ใน installment นี้
                                List<GrantDisbursementSubCategoryJpa> categorySubCategories = installment
                                                .getSubCategoriesByExpenseCategory(expenseCategory);
                                BigDecimal categoryAmount = categorySubCategories.stream()
                                                .map(GrantDisbursementSubCategoryJpa::getSupportAmount)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                                // รวมยอดทั้งหมดของ category นี้จากทุก installment
                                totalAmountByCategoryId.merge(categoryId, categoryAmount, BigDecimal::add);
                        }
                }

                // เช็คว่ายอดรวมของแต่ละ category ไม่เกิน maxSupportAmount
                for (Map.Entry<Long, BigDecimal> entry : totalAmountByCategoryId.entrySet()) {
                        Long categoryId = entry.getKey();
                        BigDecimal totalAmount = entry.getValue();
                        ProjectMapExpenseCategoryJpa category = categoryMap.get(categoryId);

                        if (totalAmount.compareTo(category.getMaxSupportAmount()) > 0) {
                                throw new BaseBadRequestException("error.disbursement.category.total_amount_exceeded",
                                                category.getCategory().getName(),
                                                category.getMaxSupportAmount(),
                                                totalAmount);
                        }
                }
        }
}
