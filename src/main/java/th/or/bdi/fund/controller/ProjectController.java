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
import th.or.bdi.fund.domain.valueobject.Option;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.entity.ExpenseCategoryJpa;
import th.or.bdi.fund.service.project.ProjectManagementService;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectSearchRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectUpdateRequest;
import th.or.bdi.fund.service.project.dto.ProjectRegistrationModeDto.ProjectRegistrationModeResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;

@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Admin - Projects", description = "จัดการโครงการทุน")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectManagementService useCase;

    @PostMapping
    @Operation(summary = "สร้างโครงการใหม่")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER })
    public ProjectResponse createProject(@Valid @RequestBody ProjectRequest request) {
        return useCase.create(request);
    }

    @GetMapping
    @Operation(summary = "รายการโครงการทั้งหมด", description = "ค้นหาและแสดงรายการโครงการแบบแบ่งหน้า สามารถค้นหาด้วยชื่อโครงการได้")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public Page<ProjectResponse> getAllProjects(
            @Parameter(description = "ชื่อโครงการ (ค้นหาในชื่อเต็มและชื่อย่อ)") @RequestParam(required = false) String projectName,
            @Parameter(description = "สถานะโครงการ") @RequestParam(required = false) String status,
            @ParameterObject Pageable pageable) {

        ProjectSearchRequest request = ProjectSearchRequest.builder()
                .projectName(projectName)
                .status(status)
                .build();

        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("createdAt").descending());
        }

        return useCase.search(request, pageable);
    }

    @GetMapping("/{projectId}")
    @Operation(summary = "ดูรายละเอียดโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
    public ProjectResponse getProjectById(@PathVariable Integer projectId) {
        return useCase.get(projectId);
    }

    @PutMapping("/{projectId}")
    @Operation(summary = "แก้ไขโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void updateProject(@PathVariable Integer projectId, @Valid @RequestBody ProjectUpdateRequest request) {
        useCase.update(projectId, request);
    }

    @DeleteMapping("/{projectId}")
    @Operation(summary = "ลบโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER })
    public void deleteProject(@PathVariable Integer projectId) {
        useCase.deleteProject(projectId);
    }

    @GetMapping("/registration-modes")
    @Operation(summary = "รายการรูปแบบการเข้ารับสมัครของโครงการทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<ProjectRegistrationModeResponse> getAllProjectRegistrationModes() {
        return useCase.getProjectRegistrationModes();
    }

    @GetMapping("/status-counts")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    @Operation(summary = "นับจำนวนโครงการตามสถานะ", description = "แสดงจำนวนโครงการในแต่ละสถานะ")
    public List<StatusCountResponse> getProjectStatusCounts() {
        return useCase.getProjectStatusCounts();
    }

    @GetMapping("/options/expense-categories")
    @Operation(summary = "รายการหมวดจ่ายทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<ExpenseCategoryJpa> getAllExpenseCategories() {
        return useCase.listExpenseCategories();
    }

    @GetMapping("/options/permissions")
    @Operation(summary = "รายการสิทธิทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<Option<String>> getAllPermissions() {
        return useCase.listPermissions();
    }

    @GetMapping("/options/organization-codes")
    @Operation(summary = "รายการรหัสองค์กรทั้งหมด")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<Option<String>> getAllOrganizationCodes() {
        return useCase.listOrganizationCodes();
    }

}
