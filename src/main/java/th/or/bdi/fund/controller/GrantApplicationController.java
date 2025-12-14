package th.or.bdi.fund.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.Option;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.grantapplication.ApplicationManagementService;
import th.or.bdi.fund.service.grantapplication.dto.ApplicationStepTracking.StepReviewRequest;
import th.or.bdi.fund.service.grantapplication.dto.ApplicationStepTracking.StepTrackingResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationSearchRequest;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationStepResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationCountByStatusResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationRequest;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationScoreResponse;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.RegisterInfomationResponse;
import th.or.bdi.fund.service.grantapplication.dto.WithdrawalDto.WithdrawalRequest;
import th.or.bdi.fund.service.grantapplication.dto.WithdrawalDto.WithdrawalResponse;
import th.or.bdi.fund.service.user.UserService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GrantApplicationController {

    private final ApplicationManagementService applicationManagementUseCase;
    private final CurrentUserService currentUserService;
    private final UserService userService;

    @GetMapping("/applications/status-counts")
    @Operation(summary = "จำนวนโครงการที่เข้าร่วม")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public List<GrantApplicationCountByStatusResponse> getApplicationCountsByStatus() {
        Long userId = currentUserService.getCurrentUserId();

        return applicationManagementUseCase.getApplicationCountsByStatus(userId);
    }

    @GetMapping("/applications")
    @Operation(summary = "ดูรายการคำขอทุนของตัวเอง")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public Page<ApplicationStepResponse> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) ApplicationStatus.Status status) {

        ApplicationSearchRequest searchRequest = ApplicationSearchRequest.builder()
                .status(status)
                .build();

        return applicationManagementUseCase.search(searchRequest,
                org.springframework.data.domain.PageRequest.of(page, size));
    }

    @GetMapping("/applications/projects/{projectId}")
    @Operation(summary = "ดูรายการคำขอทุนของโครงการที่ระบุ")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public GrantApplicationResponse getApplicationsByProject(@PathVariable Integer projectId) {
        Long userId = currentUserService.getCurrentUserId();
        return applicationManagementUseCase.getApplicationsByProject(projectId, userId);
    }

    @PostMapping("/applications")
    @Operation(summary = "ยื่นขอทุนใหม่")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public ApplicationStepResponse submitApplication(@RequestBody @Valid GrantApplicationRequest request) {

        return applicationManagementUseCase.create(request);
    }

    @GetMapping("/application/{applicationId}/my-scores")
    @Operation(summary = "ดูคะแนนของฉัน")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public GrantApplicationScoreResponse getMyScore(@PathVariable Long applicationId) {
        return applicationManagementUseCase.getMyScore(applicationId);
    }

    @GetMapping("/applications/{applicationId}")
    @Operation(summary = "ดูรายละเอียดคำขอทุน")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
    public ApplicationStepResponse getApplication(@PathVariable Long applicationId) {
        return applicationManagementUseCase.get(applicationId);
    }

    @GetMapping("/applications/{applicationId}/verify")
    @Operation(summary = "ตรวจสอบสถานะเอกสาร")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.CUSTOMER })
    public List<StepTrackingResponse> getApplicationStatusRevision(@PathVariable Long applicationId) {
        return applicationManagementUseCase.getApplicationRevision(applicationId);
    }

    @GetMapping("/applications/{applicationId}/steps")
    @Operation(summary = "ดูสถานะ step tracking ของคำขอทุน")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<StepTrackingResponse> getStepTracking(@PathVariable Long applicationId) {
        return applicationManagementUseCase.getStepTracking(applicationId);
    }

    @GetMapping("/applications/{applicationId}/steps/{stepId}")
    @Operation(summary = "ดูสถานะ step tracking ของคำขอทุนที่ระบุ")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public Object getStepTrackingDetail(@PathVariable Long applicationId, @PathVariable Long stepId) {
        return applicationManagementUseCase.getStepTrackingDetail(applicationId, stepId);
    }

    @PutMapping("/applications/{applicationId}/steps")
    @Operation(summary = "อัพเดทสถานะการตรวจสอบ step (สำหรับ admin/reviewer)")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void updateStepReviewStatus(@PathVariable Long applicationId,
            @RequestBody @Valid StepReviewRequest request) {
        applicationManagementUseCase.updateStepReviewStatus(applicationId, request);
    }

    @GetMapping("/applications/{applicationId}/withdrawals")
    @Operation(summary = "ดูรายละเอียดการสละสิทธิ์คำขอทุน")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public Page<WithdrawalResponse> getWithdrawal(@PathVariable Long applicationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return applicationManagementUseCase.getWithdrawal(applicationId, pageable);
    }

    @PostMapping("/applications/{applicationId}/withdrawals")
    @Operation(summary = "สละสิทธิ์คำขอทุน")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public void withdrawalApplication(@PathVariable Long applicationId,
            @RequestBody @Valid WithdrawalRequest request) {
        applicationManagementUseCase.withdrawalApplication(applicationId, request);
    }

    @DeleteMapping("/applications/{applicationId}/withdrawals")
    @Operation(summary = "ยกเลิกการสละสิทธิ์คำขอทุน")
    @Tag(name = "User - Grant Applications")
    @RequireRole({ RoleConstants.CUSTOMER })
    public void cancelWithdrawalApplication(@PathVariable Long applicationId) {
        applicationManagementUseCase.cancelWithdrawal(applicationId);
    }

    @PostMapping("/applications/{applicationId}/withdrawals/{withdrawalId}/approve")
    @Operation(summary = "อนุมัติการสละสิทธิ์คำขอทุน")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void approveWithdrawalApplication(@PathVariable Long applicationId, @PathVariable Long withdrawalId) {
        applicationManagementUseCase.approveWithdrawal(applicationId, withdrawalId);
    }

    @GetMapping("/applications/{applicationId}/infomations")
    @Operation(summary = "ดูข้อมูลผู้ลงทะเบียน")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public RegisterInfomationResponse getRegisterInfomation(@PathVariable Long applicationId) {
        return applicationManagementUseCase.getRegisterInfomation(applicationId);
    }

    @GetMapping("/applications/options/companies")
    @Operation(summary = "รายการบริษัทที่สังกัด")
    @RequireRole({ RoleConstants.CUSTOMER })
    @Tag(name = "User - Grant Applications")
    public List<Option<Long>> getCompanies() {
        Long userId = currentUserService.getCurrentUserId();
        return userService.listCompanies(userId);
    }

    @DeleteMapping("/applications/{applicationId}")
    @Operation(summary = "ลบคำขอทุน")
    @Tag(name = "Admin - Grant Applications")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void deleteApplication(@PathVariable Long applicationId) {
        Long userId = currentUserService.getCurrentUserId();
        applicationManagementUseCase.deleteApplication(applicationId, userId);
    }

}
