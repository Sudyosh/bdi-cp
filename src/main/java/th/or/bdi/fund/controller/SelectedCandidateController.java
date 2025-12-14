package th.or.bdi.fund.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.selectedcandidate.SelectedCandidateService;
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
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverDetailResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverListResponse;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverReviewRequest;
import th.or.bdi.fund.service.selectedcandidate.dto.WaiverDto.WaiverReviewResponse;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/selection-list")
@Tag(name = "Admin - Selection List", description = "จัดการรายชื่อผู้ผ่านคัดเลือก")
@RequiredArgsConstructor
public class SelectedCandidateController {

    private final SelectedCandidateService selectedCandidateService;

    @GetMapping("/page-info")
    @Operation(
            summary = "ดึงข้อมูลหน้ารายชื่อผู้ผ่านคัดเลือก",
            description = "ดึงข้อมูลโครงการทุนและจำนวนตามสถานะสำหรับแสดงในส่วนหัวของหน้า"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงข้อมูลสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SelectedCandidatePageResponse.class),
                            examples = @ExampleObject(
                                    name = "Page Info Response",
                                    value = """
                                            {
                                              "projectInfo": {
                                                "projectId": 1,
                                                "projectCode": "IPP-03-2568",
                                                "projectTypeName": "ประเภทโครงการทุน 1",
                                                "registrationModes": ["บุคคลธรรมดา", "นิติบุคคล"],
                                                "projectFullName": "โครงการ A",
                                                "projectShortName": "A",
                                                "status": {
                                                  "en": "PROCESSING",
                                                  "th": "กำลังดำเนินการ"
                                                }
                                              },
                                              "statusCounts": [
                                                { "label": "ทั้งหมด", "value": "ALL", "count": 20, "color": "#364B96" },
                                                { "label": "รอตรวจสอบ", "value": "PENDING_REVIEW", "count": 12, "color": "#EC920E" },
                                                { "label": "ผ่านการตรวจสอบ", "value": "PASSED_REVIEW", "count": 4, "color": "#364B96" },
                                                { "label": "ทำสัญญาเสร็จสิ้น", "value": "CONTRACT_COMPLETED", "count": 4, "color": "#63BE00" },
                                                { "label": "ส่งกลับแก้ไข", "value": "RETURNED_FOR_REVISION", "count": 4, "color": "#FF4A4B" },
                                                { "label": "ยืนยันสละสิทธิ์", "value": "CONFIRM_WITHDRAWAL", "count": 4, "color": "#D9D9D9" },
                                                { "label": "ขอสละสิทธิ์", "value": "REQUEST_WITHDRAWAL", "count": 4, "color": "#000000" },
                                                { "label": "รอเอกสาร", "value": "PENDING_DOCUMENT", "count": 4, "color": "#A1A1A1" }
                                              ]
                                            }
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public SelectedCandidatePageResponse getPageInfo(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId) {
        return selectedCandidateService.getProjectInfoAndStatusCounts(projectId);
    }

    @GetMapping("/project-info")
    @Operation(
            summary = "ดึงข้อมูลโครงการทุน",
            description = "ดึงข้อมูลโครงการทุนสำหรับแสดงในส่วนหัวของหน้า"
    )
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public ProjectInfoResponse getProjectInfo(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId) {
        return selectedCandidateService.getProjectInfo(projectId);
    }

    @GetMapping
    @Operation(
            summary = "รายชื่อผู้ผ่านคัดเลือก",
            description = "ค้นหาและแสดงรายชื่อผู้ผ่านคัดเลือกแบบแบ่งหน้า สามารถค้นหาด้วยชื่อบริษัท/ชื่อผู้ลงทะเบียน และกรองด้วยสถานะได้"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายชื่อผู้ผ่านคัดเลือกสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Selected Candidates Response",
                                    value = """
                                            {
                                              "content": [
                                                {
                                                  "rowNumber": 1,
                                                  "applicationId": 1,
                                                  "projectId": 1,
                                                  "userId": 1,
                                                  "companyId": 1,
                                                  "applicationCode": "IPP-01-2568-001",
                                                  "projectName": "โครงการ A",
                                                  "registrantName": "สมชาย รักชาติ",
                                                  "registrationMode": {
                                                    "en": "INDIVIDUAL",
                                                    "th": "บุคคลทั่วไป"
                                                  },
                                                  "status": {
                                                    "en": "PENDING_REVIEW",
                                                    "th": "รอตรวจสอบ"
                                                  },
                                                  "statusColor": "#EC920E",
                                                  "canReview": true,
                                                  "updatedAt": "2025-12-03T10:00:00"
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
    public Page<SelectedCandidateListResponse> getSelectedCandidates(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "คำค้นหา (ชื่อบริษัท หรือ ชื่อผู้ลงทะเบียน)") @RequestParam(required = false) String keyword,
            @Parameter(description = "สถานะ: SUBMIT_DOCUMENT_PENDING_REVIEW, CONTRACT_PENDING_REVIEW, CONTRACT_PASSED_REVIEW, CONTRACT_COMPLETED, SUBMIT_DOCUMENT_RETURNED_FOR_REVISION, CONTRACT_RETURNED_FOR_REVISION, SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL, SUBMIT_DOCUMENT_WITHDRAWN")
            @RequestParam(required = false) ApplicationStatus.SubmitDocumentStatus status,
            @ParameterObject Pageable pageable) {

        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("updatedAt").descending());
        }

        return selectedCandidateService.searchSelectedCandidates(projectId, keyword, status, pageable);
    }

    @GetMapping("/status-counts")
    @Operation(
            summary = "นับจำนวนผู้ผ่านคัดเลือกตามสถานะ",
            description = "แสดงจำนวนผู้ผ่านคัดเลือกในแต่ละสถานะ: ทั้งหมด, รอตรวจสอบ, ผ่านการตรวจสอบ, ทำสัญญาเสร็จสิ้น, ส่งกลับแก้ไข, ยืนยันสละสิทธิ์, ขอสละสิทธิ์, รอเอกสาร"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "นับจำนวนตามสถานะสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Status Counts Response",
                                    value = """
                                            [
                                              { "label": "ทั้งหมด", "value": "ALL", "count": 20, "color": "#364B96" },
                                              { "label": "รอตรวจสอบ", "value": "PENDING_REVIEW", "count": 12, "color": "#EC920E" },
                                              { "label": "ผ่านการตรวจสอบ", "value": "PASSED_REVIEW", "count": 4, "color": "#364B96" },
                                              { "label": "ทำสัญญาเสร็จสิ้น", "value": "CONTRACT_COMPLETED", "count": 4, "color": "#63BE00" },
                                              { "label": "ส่งกลับแก้ไข", "value": "RETURNED_FOR_REVISION", "count": 4, "color": "#FF4A4B" },
                                              { "label": "ยืนยันสละสิทธิ์", "value": "CONFIRM_WITHDRAWAL", "count": 4, "color": "#D9D9D9" },
                                              { "label": "ขอสละสิทธิ์", "value": "REQUEST_WITHDRAWAL", "count": 4, "color": "#000000" },
                                              { "label": "รอเอกสาร", "value": "PENDING_DOCUMENT", "count": 4, "color": "#A1A1A1" }
                                            ]
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<CandidateStatusCountResponse> getStatusCounts(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId) {
        return selectedCandidateService.getStatusCounts(projectId);
    }

    @GetMapping("/download")
    @Operation(
            summary = "ดาวน์โหลดข้อมูลผู้ผ่านคัดเลือก",
            description = "ดึงข้อมูลผู้ผ่านคัดเลือกทั้งหมดสำหรับ export"
    )
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<SelectedCandidateListResponse> downloadSelectedCandidates(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId) {
        return selectedCandidateService.getAllSelectedCandidates(projectId);
    }

    @GetMapping("/{applicationId}")
    @Operation(
            summary = "รายละเอียดผู้ผ่านคัดเลือก",
            description = "ดึงรายละเอียดผู้ผ่านคัดเลือกแต่ละคน รวมถึงข้อมูลลงทะเบียน, เอกสารที่ต้องแนบ, และรายการสัญญา"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายละเอียดสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SelectionDetailResponse.class),
                            examples = @ExampleObject(
                                    name = "Selection Detail Response",
                                    value = """
                                            {
                                              "applicationId": 1,
                                              "projectId": 1,
                                              "userId": 1,
                                              "companyId": 1,
                                              "applicationCode": "IPP-01-2568-001",
                                              "registrationData": {
                                                "granteeType": {
                                                  "en": "LEGAL_ENTITY",
                                                  "th": "นิติบุคคล"
                                                },
                                                "projectNameTh": "โครงการพัฒนาเทคโนโลยี AI",
                                                "projectNameEn": "AI Technology Development Project",
                                                "operationArea": "จตุจักร กรุงเทพมหานคร",
                                                "projectShortName": "AITDP",
                                                "taxId": "0105563012345",
                                                "businessType": "เทคโนโลยีสารสนเทศ",
                                                "subBusinessType": "พัฒนาซอฟต์แวร์",
                                                "techSector": {
                                                  "en": "DIGITAL",
                                                  "th": "ดิจิทัล"
                                                },
                                                "projectDescription": "โครงการพัฒนาระบบ AI สำหรับวิเคราะห์ข้อมูล"
                                              },
                                              "documents": [
                                                {
                                                  "documentId": 1,
                                                  "rowNumber": 1,
                                                  "documentName": "เอกสารแนบ1",
                                                  "submittedAt": "2025-12-03T10:00:00",
                                                  "status": {
                                                    "en": "PENDING_REVIEW",
                                                    "th": "รอตรวจสอบ"
                                                  },
                                                  "statusColor": "#EC920E",
                                                  "projectManagerReviewer": "สมชาย รักงาน",
                                                  "projectManagerReviewedAt": null,
                                                  "legalReviewer": null,
                                                  "legalReviewedAt": null,
                                                  "fileId": 123,
                                                  "canAction": true
                                                }
                                              ],
                                              "contracts": [
                                                {
                                                  "contractId": 1,
                                                  "rowNumber": 1,
                                                  "contractName": "สัญญาการรับทุน",
                                                  "submittedAt": "2025-12-03T14:00:00",
                                                  "status": {
                                                    "en": "CONTRACT_PENDING_REVIEW",
                                                    "th": "รอตรวจสอบ"
                                                  },
                                                  "statusColor": "#EC920E",
                                                  "projectManagerReviewer": null,
                                                  "projectManagerReviewedAt": null,
                                                  "legalReviewer": null,
                                                  "legalReviewedAt": null,
                                                  "directorReviewer": null,
                                                  "directorReviewedAt": null,
                                                  "fileId": 456,
                                                  "canAction": true
                                                }
                                              ]
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลผู้ผ่านคัดเลือก")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public SelectionDetailResponse getSelectionDetail(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId) {
        return selectedCandidateService.getSelectionDetail(projectId, applicationId);
    }

    // ================== Review Page Endpoints ==================

    @GetMapping("/{applicationId}/review")
    @Operation(
            summary = "หน้าตรวจสอบ",
            description = "ดึงข้อมูลหน้าตรวจสอบ รวมถึงงวดงานและแผนรายการเบิกเงินสนับสนุน และรายการเอกสาร"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงข้อมูลหน้าตรวจสอบสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReviewPageResponse.class),
                            examples = @ExampleObject(
                                    name = "Review Page Response",
                                    value = """
                                            {
                                              "installments": [
                                                {
                                                  "installmentId": 1,
                                                  "installmentNumber": 1,
                                                  "percentage": 25,
                                                  "deliverDate": "2568-06-15",
                                                  "maxSupportAmount": 125000.00,
                                                  "categories": [
                                                    {
                                                      "categoryId": 1,
                                                      "categoryNumber": 1,
                                                      "subCategories": [
                                                        {
                                                          "subCategoryId": 1,
                                                          "subCategoryCode": "1.1",
                                                          "categoryName": "ค่าออกแบบ UX/UI",
                                                          "supportPerCategoryPercent": 25,
                                                          "maxSupportAmount": 125000.00,
                                                          "bdiSupportPercent": 50,
                                                          "requestedAmount": 75000.00,
                                                          "totalRequestedAmount": 125000.00
                                                        }
                                                      ]
                                                    }
                                                  ]
                                                }
                                              ],
                                              "documents": [
                                                {
                                                  "documentId": 1,
                                                  "documentName": "แผนการเงิน",
                                                  "status": { "en": "PENDING_REVIEW", "th": "รอตรวจสอบ" },
                                                  "statusColor": "#EC920E",
                                                  "isSelected": true,
                                                  "documentType": "FINANCIAL_PLAN"
                                                },
                                                {
                                                  "documentId": 2,
                                                  "documentName": "เอกสารที่ 1",
                                                  "status": { "en": "DOCUMENTS_COMPLETED", "th": "เอกสารครบถ้วน" },
                                                  "statusColor": "#63BE00",
                                                  "isSelected": false,
                                                  "documentType": "DOCUMENT_1"
                                                }
                                              ],
                                              "financialPlanStatus": { "en": "PENDING_REVIEW", "th": "รอตรวจสอบ" },
                                              "financialPlanStatusColor": "#EC920E"
                                            }
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public ReviewPageResponse getReviewPage(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "ประเภทเอกสารที่เลือก (FINANCIAL_PLAN, DOCUMENT_1, DOCUMENT_2, ...)")
            @RequestParam(required = false, defaultValue = "FINANCIAL_PLAN") String documentType) {
        return selectedCandidateService.getReviewPage(projectId, applicationId, documentType);
    }

    @PutMapping("/{applicationId}/review/{documentType}")
    @Operation(
            summary = "พิจารณาเอกสาร",
            description = "อัพเดทสถานะการพิจารณาเอกสาร (ผ่านพิจารณา / แก้ไขเอกสาร)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "บันทึกผลการพิจารณาสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReviewDocumentResponse.class),
                            examples = @ExampleObject(
                                    name = "Review Document Response",
                                    value = """
                                            {
                                              "success": true,
                                              "message": "บันทึกผลการพิจารณาเรียบร้อย",
                                              "newStatus": { "en": "DOCUMENTS_COMPLETED", "th": "เอกสารครบถ้วน" },
                                              "newStatusColor": "#63BE00"
                                            }
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM })
    public ReviewDocumentResponse reviewDocument(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "ประเภทเอกสาร (FINANCIAL_PLAN, DOCUMENT_1, DOCUMENT_2, ...)")
            @PathVariable String documentType,
            @RequestBody ReviewDocumentRequest request) {
        return selectedCandidateService.reviewDocument(projectId, applicationId, documentType, request);
    }

    // ================== Approve All Documents Endpoints ==================

    @PostMapping("/{applicationId}/approve-all")
    @Operation(
            summary = "ผ่านทุกกรณี",
            description = "บันทึกข้อมูลผ่านทุกกรณีในเอกสารที่ต้องแนบในโครงการ และอัพเดทสถานะเอกสารทั้งหมดเป็นผ่านพิจารณา"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ผ่านทุกกรณีสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApproveAllDocumentsResponse.class),
                            examples = @ExampleObject(
                                    name = "Approve All Response",
                                    value = """
                                            {
                                              "success": true,
                                              "message": "ผ่านทุกกรณีเรียบร้อย",
                                              "updatedDocumentCount": 6
                                            }
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public ApproveAllDocumentsResponse approveAllDocuments(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @RequestBody ApproveAllDocumentsRequest request) {
        return selectedCandidateService.approveAllDocuments(projectId, applicationId, request);
    }

    // ================== Waiver (สละสิทธิ์) Endpoints ==================

    @GetMapping("/{applicationId}/waivers")
    @Operation(
            summary = "รายการขอสละสิทธิ์",
            description = "ดึงรายการขอสละสิทธิ์ของผู้ผ่านคัดเลือก"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายการขอสละสิทธิ์สำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Waiver List Response",
                                    value = """
                                            [
                                              {
                                                "waiverId": 1,
                                                "rowNumber": 1,
                                                "documentName": "ขอสละสิทธิ์",
                                                "submittedAt": "2025-12-03T10:00:00",
                                                "status": {
                                                  "en": "PENDING_REVIEW",
                                                  "th": "รอตรวจสอบ"
                                                },
                                                "statusColor": "#EC920E",
                                                "reviewerName": null,
                                                "reviewedAt": null,
                                                "canAction": true
                                              }
                                            ]
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<WaiverListResponse> getWaivers(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId) {
        return selectedCandidateService.getWaivers(projectId, applicationId);
    }

    @GetMapping("/{applicationId}/waivers/{waiverId}")
    @Operation(
            summary = "รายละเอียดขอสละสิทธิ์",
            description = "ดึงรายละเอียดขอสละสิทธิ์สำหรับตรวจสอบ (Modal)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายละเอียดขอสละสิทธิ์สำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = WaiverDetailResponse.class),
                            examples = @ExampleObject(
                                    name = "Waiver Detail Response",
                                    value = """
                                            {
                                              "waiverId": 1,
                                              "documentName": "ขอสละสิทธิ์",
                                              "status": {
                                                "en": "PENDING_REVIEW",
                                                "th": "รอตรวจสอบ"
                                              },
                                              "statusColor": "#EC920E",
                                              "confirmWithdrawal": true,
                                              "reason": "ไม่สามารถดำเนินโครงการต่อได้เนื่องจากขาดทุนทรัพย์",
                                              "submittedAt": "2025-12-03T10:00:00",
                                              "reviewerName": null,
                                              "reviewedAt": null,
                                              "canAction": true
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลขอสละสิทธิ์")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public WaiverDetailResponse getWaiverDetail(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัสขอสละสิทธิ์") @PathVariable Long waiverId) {
        return selectedCandidateService.getWaiverDetail(projectId, applicationId, waiverId);
    }

    @PutMapping("/{applicationId}/waivers/{waiverId}/review")
    @Operation(
            summary = "ตรวจสอบการขอสละสิทธิ์",
            description = "ตรวจสอบและอนุมัติหรือปฏิเสธการขอสละสิทธิ์"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ตรวจสอบการขอสละสิทธิ์สำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = WaiverReviewResponse.class),
                            examples = @ExampleObject(
                                    name = "Waiver Review Response",
                                    value = """
                                            {
                                              "success": true,
                                              "message": "บันทึกผลการตรวจสอบเรียบร้อย",
                                              "newStatus": {
                                                "en": "CONFIRM_WITHDRAWAL",
                                                "th": "ยืนยันสละสิทธิ์"
                                              },
                                              "newStatusColor": "#63BE00"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง"),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลขอสละสิทธิ์")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public WaiverReviewResponse reviewWaiver(
            @Parameter(description = "รหัสโครงการ") @PathVariable Integer projectId,
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัสขอสละสิทธิ์") @PathVariable Long waiverId,
            @RequestBody WaiverReviewRequest request) {
        return selectedCandidateService.reviewWaiver(projectId, applicationId, waiverId, request);
    }
}
