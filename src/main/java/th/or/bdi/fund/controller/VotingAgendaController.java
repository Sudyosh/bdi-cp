package th.or.bdi.fund.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;
import th.or.bdi.fund.service.votingagenda.VotingAgendaService;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaGroupDto.VotingAgendaParticipantSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaGroupDto.VotingAgendaProjectSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemResponse;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemScoreRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemUpdateMeetingResolutionRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemUpdateRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaParticipantsScoresResponse;

@RestController
@RequestMapping("/api/v1/voting-agendas")
@Tag(name = "Admin - Voting Agenda", description = "จัดการวาระการประชุม")
@RequiredArgsConstructor
public class VotingAgendaController {

    private final VotingAgendaService votingAgendaService;
    private final CurrentUserService currentUserService;

    @GetMapping("/projects")
    @Operation(summary = "ดูรายการวาระพิจารณาลงคะแนนของโครงการทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public Page<ProjectResponse> getVotingAgendaProjects(
            @ParameterObject Pageable pageable,
            @Parameter(description = "Search by project name") @RequestParam(value = "projectName", defaultValue = "") String projectName,
            @Parameter(description = "Search by status") @RequestParam(value = "status", defaultValue = "") VotingAgendaStatus status) {

        VotingAgendaProjectSearchRequest request = VotingAgendaProjectSearchRequest.builder()
                .projectName(projectName)
                .status(status)
                .build();

        // default sort by createdAt descending
        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("createdAt").descending());
        }

        return votingAgendaService.searchProject(request, pageable);
    }

    @GetMapping("/projects/status-counts")
    @Operation(summary = "นับจำนวนวาระการประชุมตามสถานะ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public List<StatusCountResponse> getVotingAgendaStatusCounts() {
        return votingAgendaService.countByStatus();
    }

    @GetMapping("/voting-agenda-items")
    @Operation(summary = "ดูรายการวาระการพิจารณาลงคะแนนทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public Page<VotingAgendaItemResponse> searchVotingAgendaItems(@ParameterObject Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) VotingAgendaStatus status) {

        Long userId = currentUserService.getCurrentUserId();
        VotingAgendaItemSearchRequest request = VotingAgendaItemSearchRequest.builder()
                .search(search)
                .status(status)
                .userId(userId)
                .build();

        // default sort by createdAt descending
        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("createdAt").ascending());
        }

        return votingAgendaService.searchVotingAgendaItems(request, pageable);
    }

    @GetMapping("/voting-agenda-items/status-counts")
    @Operation(summary = "นับจำนวนวาระพิจารณาลงคะแนนตามสถานะ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public List<StatusCountResponse> getVotingAgendaItemsStatusCounts() {
        Long userId = currentUserService.getCurrentUserId();
        return votingAgendaService.getVotingAgendaItemsStatusCounts(userId);
    }

    @GetMapping("/projects/{projectId}/voting-agenda-items")
    @Operation(summary = "ดูรายการวาระพิจารณาลงคะแนนของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER,
            RoleConstants.UM_PROJECT_ASSISTANT })
    public List<VotingAgendaItemResponse> getVotingAgendaItems(
            @PathVariable Integer projectId) {
        return votingAgendaService.getVotingAgendaItems(projectId);
    }

    @PostMapping("/projects/{projectId}/voting-agenda-items")
    @Operation(summary = "สร้างวาระพิจารณาลงคะแนนของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void createVotingAgendaItem(
            @PathVariable("projectId") Integer projectId,
            @RequestBody @Valid VotingAgendaItemRequest request) {
        votingAgendaService.createVotingAgendaItem(projectId, request);
    }

    @PostMapping("/voting-agenda-items/{votingAgendaItemId}/approve")
    @Operation(summary = "รับรองผลวาระพิจารณาลงคะแนน")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_WORKING_GROUP, RoleConstants.UM_DIRECTOR_OF_BDI })
    public void approveVotingAgendaItem(@PathVariable Long votingAgendaItemId) {
        Long userId = currentUserService.getCurrentUserId();
        votingAgendaService.certifyVotingAgendaResult(votingAgendaItemId, userId);
    }

    @GetMapping("/projects/{projectId}/voting-agenda-items/{votingAgendaItemId}")
    @Operation(summary = "ดูรายละเอียดวาระการประชุม")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public VotingAgendaItemResponse getVotingAgendaItem(
            @PathVariable Integer projectId,
            @PathVariable Long votingAgendaItemId) {
        return votingAgendaService.getVotingAgendaItem(projectId, votingAgendaItemId);
    }

    @PutMapping("/projects/{projectId}/voting-agenda-items/{votingAgendaItemId}")
    @Operation(summary = "อัปเดตรายละเอียดวาระการประชุม")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void updateVotingAgendaItem(
            @PathVariable Integer projectId,
            @PathVariable Long votingAgendaItemId,
            @RequestBody @Valid VotingAgendaItemUpdateRequest request) {
        votingAgendaService.updateVotingAgendaItem(projectId, votingAgendaItemId, request);
    }

    @PutMapping("/projects/{projectId}/voting-agenda-items/{votingAgendaItemId}/meeting-resolution")
    @Operation(summary = "อัปเดตมติที่ประชุม")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void updateVotingAgendaItem(
            @PathVariable Integer projectId,
            @PathVariable Long votingAgendaItemId,
            @RequestBody @Valid VotingAgendaItemUpdateMeetingResolutionRequest request) {
        votingAgendaService.updateMeetingResolution(projectId, votingAgendaItemId, request);
    }

    @PutMapping("/projects/{projectId}/voting-agenda-items/{votingAgendaItemId}/scores")
    @Operation(summary = "ลงคะแนนวาระการประชุม")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER })
    public void scoreVotingAgendaItem(
            @PathVariable Integer projectId,
            @PathVariable Long votingAgendaItemId,
            @RequestBody @Valid VotingAgendaItemScoreRequest request) {
        votingAgendaService.updateScoreVotingAgendaItem(projectId, votingAgendaItemId, request);
    }

    @DeleteMapping("/projects/{projectId}/voting-agenda-items/{votingAgendaItemId}")
    @Operation(summary = "ยกเลิกวาระพิจารณาลงคะแนนของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER })
    public void cancelVotingAgendaItem(
            @PathVariable Integer projectId,
            @PathVariable Long votingAgendaItemId) {
        votingAgendaService.cancelVotingAgendaItem(projectId, votingAgendaItemId);
    }

    @GetMapping("/projects/{projectId}/participants")
    @Operation(summary = "ดูรายชื่อผู้ลงทะเบียนของโครงการทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER,
            RoleConstants.UM_PROJECT_ASSISTANT })
    public Page<VotingAgendaParticipantsScoresResponse> getVotingAgendaParticipants(
            @PathVariable Integer projectId,
            @ParameterObject Pageable pageable,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "children") String criteriaLevel) {

        VotingAgendaParticipantSearchRequest request = VotingAgendaParticipantSearchRequest.builder()
                .status(status)
                .search(search)
                .criteria(criteriaLevel)
                .build();

        // default sort by createdAt descending
        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("registeredAt").descending());
        }

        return votingAgendaService.getParticipantsScores(projectId, request,
                pageable);
    }

    @GetMapping("/projects/{projectId}/participants/status-counts")
    @Operation(summary = "นับจำนวนผู้เข้าร่วมโครงการตามสถานะ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public List<StatusCountResponse> getParticipantsStatusCounts(@PathVariable Integer projectId) {
        return votingAgendaService.getParticipantsStatusCounts(projectId);
    }

}
