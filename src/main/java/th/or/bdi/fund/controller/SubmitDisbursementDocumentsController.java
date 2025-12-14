package th.or.bdi.fund.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.approvalletter.DisbursementService;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.DisbursementRevisionResponse;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubmitDisbursementRequest;
import th.or.bdi.fund.service.approvalletter.dto.SubmitDisbursementDto.SubmitDisbursementResponse;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;

@RestController
@RequestMapping("/api/v1/submit-disbursement-documents")
@Tag(name = "User - Submit disbursement documents", description = "จัดการเอกสารเบิกเงินสนับสนุน")
@RequiredArgsConstructor
public class SubmitDisbursementDocumentsController {

    private final DisbursementService disbursementService;
    private final CurrentUserService currentUserService;

    @GetMapping("")
    @Operation(summary = "ดูรายชื่อโครงการทุนที่ผ่านการคัดเลือก")
    @RequireRole({ RoleConstants.CUSTOMER })
    public Page<GrantApplicationResponse> getListOfSelectedScholarshipProjects(
            @ParameterObject Pageable pageable) {

        Long userId = currentUserService.getCurrentUserId();

        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("updatedAt").descending());
        }

        return disbursementService.getListOfSelectedScholarshipProjects(userId, pageable);
    }

    @GetMapping("/applications/{applicationId}")
    @Operation(summary = "ดูรายละเอียดงวดงานและการเบิกเงินสนับสนุน")
    @RequireRole({ RoleConstants.CUSTOMER })
    public SubmitDisbursementResponse getDisbursementDetails(@PathVariable Long applicationId) {
        Long userId = currentUserService.getCurrentUserId();
        return disbursementService.getDisbursement(userId, applicationId);
    }

    @GetMapping("/applications/{applicationId}/verify")
    @Operation(summary = "ค้นหาสถานะเอกสารที่ต้องแก้ไข")
    @RequireRole({ RoleConstants.CUSTOMER })
    public DisbursementRevisionResponse getDisbursementRevision(@PathVariable Long applicationId) {
        Long userId = currentUserService.getCurrentUserId();
        return disbursementService.getDisbursementRevision(userId, applicationId);
    }

    @PostMapping("/applications/{applicationId}")
    @Operation(summary = "สร้างเอกสารงวดงานและการเบิกเงินสนับสนุน")
    @RequireRole({ RoleConstants.CUSTOMER })
    public void submitDisbursementAndDocument(@PathVariable Long applicationId,
            @RequestBody @Valid SubmitDisbursementRequest request) {
        Long userId = currentUserService.getCurrentUserId();

        disbursementService.submmitDisbursementDocument(userId, applicationId, request);
    }

}
