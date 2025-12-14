package th.or.bdi.fund.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.ProjectStatus;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.project.ProjectManagementService;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ContractListResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;

@RestController
@RequestMapping("/api/v1/contractslist")
@Tag(name = "Admin - Contract List", description = "จัดการรายการสัญญา")
@RequiredArgsConstructor
public class ContractListController {

    private final ProjectManagementService projectManagementService;

    @GetMapping
    @Operation(
            summary = "รายการสัญญา (Contract List)",
            description = "ดึงรายการสัญญาจากโครงการทุน พร้อมข้อมูล: ลำดับ, รหัสโครงการ, ชื่อโครงการทุน, อัพเดตล่าสุดเมื่อ, สถานะสัญญา สามารถค้นหาด้วยชื่อโครงการและกรองด้วยสถานะสัญญาได้"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายการสัญญาสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ContractListPageResponse.class),
                            examples = @ExampleObject(
                                    name = "Contract List Response",
                                    value = """
                                            {
                                              "content": [
                                                {
                                                  "rowNumber": 1,
                                                  "projectId": 1,
                                                  "projectCode": "BDI-2568-001",
                                                  "projectFullName": "ชื่อโครงการทุน",
                                                  "updatedAt": "2025-12-03T10:00:00",
                                                  "contractStatus": {
                                                    "en": "PROCESSING",
                                                    "th": "กำลังดำเนินการ"
                                                  }
                                                }
                                              ],
                                              "totalElements": 100,
                                              "totalPages": 10,
                                              "number": 0,
                                              "size": 10
                                            }
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public Page<ContractListResponse> getContractList(
            @Parameter(description = "ชื่อโครงการ (ค้นหาแบบ partial match)") @RequestParam(required = false) String projectName,
            @Parameter(description = "สถานะสัญญา: PROCESSING, PENDING_REVIEW, PENDING_SIGNOFF, COMPLETED, CANCELLED") @RequestParam(required = false) ProjectStatus.ContractStatus contractStatus,
            @ParameterObject Pageable pageable) {
        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("updatedAt").descending());
        }
        return projectManagementService.getContractList(projectName, contractStatus, pageable);
    }

    @GetMapping("/status-counts")
    @Operation(
            summary = "นับจำนวนสัญญาตามสถานะ",
            description = "แสดงจำนวนสัญญาในแต่ละสถานะ: ทั้งหมด, กำลังดำเนินการ, รอตรวจสอบ, รอลงนาม, ทำสัญญาเสร็จสิ้น, ยกเลิก"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "นับจำนวนสัญญาตามสถานะสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Contract Status Counts Response",
                                    value = """
                                            [
                                              { "label": "ทั้งหมด", "value": "ALL", "count": 100 },
                                              { "label": "กำลังดำเนินการ", "value": "PROCESSING", "count": 25 },
                                              { "label": "รอตรวจสอบ", "value": "PENDING_REVIEW", "count": 20 },
                                              { "label": "รอลงนาม", "value": "PENDING_SIGNOFF", "count": 15 },
                                              { "label": "ทำสัญญาเสร็จสิ้น", "value": "COMPLETED", "count": 30 },
                                              { "label": "ยกเลิก", "value": "CANCELLED", "count": 10 }
                                            ]
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<StatusCountResponse> getContractStatusCounts() {
        return projectManagementService.getContractStatusCounts();
    }

    // Schema class for Swagger documentation
    @Schema(description = "Page response for Contract List")
    private static class ContractListPageResponse extends org.springframework.data.domain.PageImpl<ContractListResponse> {
        public ContractListPageResponse() {
            super(java.util.Collections.emptyList());
        }
    }

}
