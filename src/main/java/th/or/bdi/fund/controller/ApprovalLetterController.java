package th.or.bdi.fund.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.approvalletter.ApprovalLetterService;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.EsarabunRequest;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.ProjectApprovalResultSearchRequest;
import th.or.bdi.fund.service.approvalletter.dto.ProjectApprovalResultDto.ProjectCandidatesResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;

@RestController
@RequestMapping("/api/v1/approval-letters")
@Tag(name = "Admin - Approval Letters", description = "จัดการหนังสือแจ้งผลอนุมัติโครงการ")
@RequiredArgsConstructor
public class ApprovalLetterController {

        private final ApprovalLetterService approvalLetterService;

        @GetMapping("")
        @Operation(summary = "ดูรายการหนังสือแจ้งผลอนุมัติโครงการ")
        @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER,
                        RoleConstants.UM_PROJECT_ASSISTANT,
                        RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
                        RoleConstants.UM_SUBCOMMITEE })
        public Page<ProjectResponse> getApprovalLetter(
                        @ParameterObject Pageable pageable,
                        @Parameter(description = "ชื่อโครงการ (ค้นหาในชื่อเต็มและชื่อย่อ)") @RequestParam(required = false) String projectName,
                        @Parameter(description = "สถานะโครงการ") @RequestParam(required = false) String status) {

                ProjectApprovalResultSearchRequest request = ProjectApprovalResultSearchRequest.builder()
                                .projectName(projectName)
                                .status(status)
                                .build();

                if (pageable.getSort().isEmpty()) {
                        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                                        Sort.by("createdAt").descending());
                }

                return approvalLetterService.getProjectApprovalResult(request, pageable);
        }

        @GetMapping("/status-counts")
        @Operation(summary = "นับจำนวนหนังสือแจ้งผลอนุมัติโครงการตามสถานะ")
        @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER,
                        RoleConstants.UM_PROJECT_ASSISTANT,
                        RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
                        RoleConstants.UM_SUBCOMMITEE })
        public List<StatusCountResponse> getApprovalLetterStatusCounts() {
                return approvalLetterService.getProjectApprovalResultStatusCounts();
        }

        @GetMapping("/projects/{projectId}/candidates")
        @Operation(summary = "ดูรายชื่อผู้ผ่านการคัดเลือกของโครงการ")
        @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER,
                        RoleConstants.UM_PROJECT_ASSISTANT,
                        RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
                        RoleConstants.UM_SUBCOMMITEE })
        public List<ProjectCandidatesResponse> getCandidates(@PathVariable Integer projectId) {
                return approvalLetterService.getCandidatesByProject(projectId);
        }

        @PatchMapping("/esarabun")
        @Operation(summary = "อัพเดท eSarabun ของคำขอทุน")
        @RequireRole({ RoleConstants.ADMINISTRATOR,
                        RoleConstants.UM_LEGAL_TEAM,
                        RoleConstants.UM_DIRECTOR_OF_BDI })
        public void updateEsarabun(@RequestBody EsarabunRequest requests) {
                approvalLetterService.updateEsarabuns(requests);
        }

        @PostMapping("/projects/{projectId}")
        @Operation(summary = "ยืนยันหนังสือแจ้งผลอนุมัติโครงการ")
        @RequireRole({ RoleConstants.ADMINISTRATOR,
                        RoleConstants.UM_LEGAL_TEAM,
                        RoleConstants.UM_DIRECTOR_OF_BDI })
        public void confirmApproveLatterProject(@PathVariable Integer projectId) {
                approvalLetterService.confirmSignOffSuccess(projectId);
        }
}
