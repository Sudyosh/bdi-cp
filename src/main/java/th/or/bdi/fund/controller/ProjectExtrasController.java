package th.or.bdi.fund.controller;

import java.util.List;
import java.util.Set;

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
import io.swagger.v3.oas.annotations.tags.Tags;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.CommitteeType;
import th.or.bdi.fund.domain.valueobject.FormSection;
import th.or.bdi.fund.domain.valueobject.ProjectPermission;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.project.ProjectManagementService;
import th.or.bdi.fund.service.project.dto.ProjectCommitteeDto.ProjectCommitteeResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDocumentRequest;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectDocumentResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldRequest;
import th.or.bdi.fund.service.project.dto.ProjectDynamicFieldDto.ProjectDynamicFieldResponse;
import th.or.bdi.fund.service.project.dto.ProjectRegistrationModeDto.ProjectRegistrationModeResponse;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectExtrasController {
    private final ProjectManagementService usecase;
    private final CurrentUserService currentUserService;

    // Project Details
    @GetMapping("/{id}/details")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ"),
            @Tag(name = "User - Project Extras", description = "ดูข้อมูลเพิ่มเติมของโครงการ") })
    @Operation(summary = "ดูรายละเอียดโครงการแบบครบถ้วน")
    public ProjectResponse getProjectDetails(@PathVariable Integer id) {
        return usecase.getWithDetails(id);
    }

    // Project Documents
    @GetMapping("/{id}/documents")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ"),
            @Tag(name = "User - Project Extras", description = "ดูข้อมูลเพิ่มเติมของโครงการ") })
    @Operation(summary = "รายการเอกสารของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
    public List<ProjectDocumentResponse> getProjectDocuments(@PathVariable Integer id) {
        return usecase.getProjectDocuments(id);
    }

    @PostMapping("/{id}/documents")
    @Operation(summary = "เพิ่มเอกสารใหม่ให้โครงการ")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER })
    public void addProjectDocument(@PathVariable Integer id, @Valid @RequestBody ProjectDocumentRequest request) {
        usecase.addProjectDocument(id, request);
    }

    @PutMapping("/{id}/documents/{documentId}")
    @Operation(summary = "แก้ไขเอกสารของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    public void updateProjectDocument(@PathVariable Integer id, @PathVariable Long documentId,
            @Valid @RequestBody ProjectDocumentRequest request) {
        usecase.updateProjectDocument(id, documentId, request);
    }

    @DeleteMapping("/{id}/documents/{documentId}")
    @Operation(summary = "ลบเอกสารของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER })
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    public void deleteProjectDocument(@PathVariable Integer id, @PathVariable Long documentId) {
        usecase.removeProjectDocument(id, documentId);
    }

    // Project Committees
    @GetMapping("/{id}/committees")
    @Operation(summary = "รายชื่อคณะกรรมการตามประเภท")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    public List<ProjectCommitteeResponse> getProjectCommittees(@PathVariable Integer id,
            @RequestParam("type") CommitteeType.Type type) {
        return usecase.getCommitteeMembers(id, type);
    }

    @PostMapping("/{id}/committees")
    @Operation(summary = "เพิ่มสมาชิกคณะกรรมการให้โครงการ")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void addCommitteeMember(@PathVariable Integer id,
            @RequestParam("userId") Long userId,
            @RequestParam("type") CommitteeType.Type type,
            @RequestBody(required = false) Set<ProjectPermission> permissions) {
        usecase.assignCommitteeMember(id, userId, type, permissions);
    }

    @DeleteMapping("/{id}/committees/{userId}")
    @Operation(summary = "ลบสมาชิกคณะกรรมการจากโครงการ")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void removeCommitteeMember(@PathVariable Integer id,
            @PathVariable Long userId,
            @RequestParam("type") CommitteeType.Type type) {
        usecase.removeCommitteeMember(id, userId, type);
    }

    // Project Dynamic Forms
    @GetMapping("/{id}/forms")
    @Tags({
            @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ"),
            @Tag(name = "User - Project Extras", description = "ดูข้อมูลเพิ่มเติมของโครงการ")
    })
    @Operation(summary = "รายการแบบฟอร์มไดนามิกของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
    public List<ProjectDynamicFieldResponse> getProjectForms(@PathVariable Integer id,
            @Valid @RequestParam(value = "section", required = false, defaultValue = "") FormSection section) {

        Long userId = null;
        boolean hasCustomerRole = currentUserService.hasRole(RoleConstants.CUSTOMER);
        if (hasCustomerRole) {
            userId = currentUserService.getCurrentUserId();
        }

        if (section == null) {
            List<ProjectDynamicFieldResponse> legal = usecase.getDynamicForms(id, FormSection.LEGAL_ENTITY, userId);
            List<ProjectDynamicFieldResponse> required = usecase.getDynamicForms(id, FormSection.LEGAL_ENTITY_DOCUMENT,
                    userId);
            List<ProjectDynamicFieldResponse> individual = usecase.getDynamicForms(id, FormSection.INDIVIDUAL, userId);
            List<ProjectDynamicFieldResponse> individualRequired = usecase.getDynamicForms(id,
                    FormSection.INDIVIDUAL_DOCUMENT, userId);
            legal.addAll(required);
            legal.addAll(individual);
            legal.addAll(individualRequired);
            return legal;
        }

        return usecase.getDynamicForms(id, section, userId);
    }

    @PostMapping("/{id}/forms")
    @Operation(summary = "เพิ่มแบบฟอร์มไดนามิกให้โครงการ")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void addProjectForm(@PathVariable Integer id, @Valid @RequestBody ProjectDynamicFieldRequest request) {
        usecase.addDynamicForm(id, request);
    }

    @PutMapping("/{id}/forms/{formId}")
    @Operation(summary = "แก้ไขแบบฟอร์มไดนามิกของโครงการ")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void updateProjectForm(@PathVariable Integer id, @PathVariable Long formId,
            @Valid @RequestBody ProjectDynamicFieldRequest request) {
        usecase.updateDynamicForm(id, formId, request);
    }

    @DeleteMapping("/{id}/forms/{formId}")
    @Operation(summary = "ลบแบบฟอร์มไดนามิกของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    public void deleteProjectForm(@PathVariable Integer id, @PathVariable Long formId) {
        usecase.removeDynamicForm(id, formId);
    }

    // Project Registration Modes
    @GetMapping("/{id}/registration-modes")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ"),
            @Tag(name = "User - Project Extras", description = "ดูข้อมูลเพิ่มเติมของโครงการ") })
    @Operation(summary = "รูปแบบการเข้ารับสมัครของโครงการ")
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
    public List<ProjectRegistrationModeResponse> getProjectRegistrationModes(@PathVariable Integer id) {
        return usecase.getProjectRegistrationModes(id);
    }

    @PutMapping("/{id}/registration-modes")
    @Operation(summary = "ตั้งค่ารูปแบบการเข้ารับสมัครของโครงการ")
    @Tags({ @Tag(name = "Admin - Project Extras", description = "จัดการข้อมูลเพิ่มเติมของโครงการ") })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public void updateProjectRegistrationModes(@PathVariable Integer id, @RequestBody List<Long> modeIds) {
        usecase.setProjectRegistrationModes(id, modeIds);
    }
}
