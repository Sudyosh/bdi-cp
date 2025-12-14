package th.or.bdi.fund.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
import th.or.bdi.fund.service.disbursement.DisbursementListService;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementFullDetailResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementListResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewDetailResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewPageResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewRequest;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementReviewResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DisbursementStatusCountResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DocumentReviewRequest;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.DocumentReviewResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ExNumberRequest;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ExNumberResponse;
import th.or.bdi.fund.service.disbursement.dto.DisbursementListDto.ReceiptInfoResponse;

@RestController
@RequestMapping("/api/v1/disbursements")
@Tag(name = "Admin - Disbursement List", description = "จัดการรายการเบิกเงินสนับสนุน")
@RequiredArgsConstructor
public class DisbursementListController {

    private final DisbursementListService disbursementListService;

    @GetMapping
    @Operation(
            summary = "รายการเบิกเงินสนับสนุน",
            description = "ค้นหาและแสดงรายการเบิกเงินสนับสนุนแบบแบ่งหน้า สามารถค้นหาด้วยรหัสทุนหรือชื่อทุน และกรองด้วยสถานะได้"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายการเบิกเงินสนับสนุนสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DisbursementListPageResponse.class),
                            examples = @ExampleObject(
                                    name = "Disbursement List Response",
                                    value = """
                                            {
                                              "content": [
                                                {
                                                  "rowNumber": 1,
                                                  "applicationCode": "IPP-03-2568-003",
                                                  "projectName": "โครงการ C",
                                                  "installment": "งวด 2",
                                                  "installmentNumber": 2,
                                                  "amount": 125000.00,
                                                  "requestDate": "2025-04-14",
                                                  "status": {
                                                    "en": "PENDING_REVIEW",
                                                    "th": "รอตรวจสอบ"
                                                  },
                                                  "statusColor": "#EC920E",
                                                  "canReview": true,
                                                  "applicationId": 1,
                                                  "disbursementPlanId": 1,
                                                  "installmentId": 2,
                                                  "updatedAt": "2025-04-14T10:00:00"
                                                }
                                              ],
                                              "totalElements": 24,
                                              "totalPages": 3,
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
    public Page<DisbursementListResponse> getDisbursementList(
            @Parameter(description = "คำค้นหา (รหัสทุน หรือ ชื่อทุน)") @RequestParam(required = false) String keyword,
            @Parameter(description = "สถานะ: PENDING_REVIEW, PENDING_EX, APPROVED, RETURNED_FOR_REVISION")
            @RequestParam(required = false) ApplicationStatus.DisbursementStatus status,
            @ParameterObject Pageable pageable) {

        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("updatedAt").descending());
        }

        return disbursementListService.searchDisbursements(keyword, status, pageable);
    }

    @GetMapping("/status-counts")
    @Operation(
            summary = "นับจำนวนการเบิกเงินตามสถานะ",
            description = "แสดงจำนวนการเบิกเงินในแต่ละสถานะ: ทั้งหมด, รอตรวจสอบ, รอหมายเลข EX, อนุมัติ, ส่งกลับแก้ไข"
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
                                              { "label": "ทั้งหมด", "value": "ALL", "count": 24, "color": "#364B96" },
                                              { "label": "รอตรวจสอบ", "value": "PENDING_REVIEW", "count": 13, "color": "#EC920E" },
                                              { "label": "รอหมายเลข EX", "value": "PENDING_EX", "count": 5, "color": "#364B96" },
                                              { "label": "อนุมัติ", "value": "APPROVED", "count": 5, "color": "#63BE00" },
                                              { "label": "ส่งกลับแก้ไข", "value": "RETURNED_FOR_REVISION", "count": 4, "color": "#FF4A4B" }
                                            ]
                                            """
                            )
                    )
            )
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public List<DisbursementStatusCountResponse> getStatusCounts() {
        return disbursementListService.getStatusCounts();
    }

    @GetMapping("/{applicationId}/installments/{installmentId}")
    @Operation(
            summary = "รายละเอียดการเบิกเงิน",
            description = "ดึงรายละเอียดการเบิกเงินสำหรับตรวจสอบ"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายละเอียดสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DisbursementReviewDetailResponse.class),
                            examples = @ExampleObject(
                                    name = "Review Detail Response",
                                    value = """
                                            {
                                              "disbursementPlanId": 1,
                                              "installmentId": 2,
                                              "applicationCode": "IPP-03-2568-003",
                                              "projectName": "โครงการ C",
                                              "installment": "งวด 2",
                                              "installmentNumber": 2,
                                              "requestedAmount": 125000.00,
                                              "requestDate": "2025-04-14",
                                              "status": {
                                                "en": "PENDING_REVIEW",
                                                "th": "รอตรวจสอบ"
                                              },
                                              "statusColor": "#EC920E",
                                              "reviewerComment": null,
                                              "reviewedAt": null,
                                              "reviewerName": null,
                                              "canAction": true
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลการเบิกเงิน")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public DisbursementReviewDetailResponse getReviewDetail(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId) {
        return disbursementListService.getReviewDetail(applicationId, installmentId);
    }

    @PutMapping("/{applicationId}/installments/{installmentId}/review")
    @Operation(
            summary = "ตรวจสอบการเบิกเงิน",
            description = "อัพเดทสถานะการตรวจสอบการเบิกเงิน (อนุมัติ / รอหมายเลข EX / ส่งกลับแก้ไข)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "บันทึกผลการตรวจสอบสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DisbursementReviewResponse.class),
                            examples = @ExampleObject(
                                    name = "Review Response",
                                    value = """
                                            {
                                              "success": true,
                                              "message": "บันทึกผลการตรวจสอบเรียบร้อย",
                                              "newStatus": {
                                                "en": "APPROVED",
                                                "th": "อนุมัติ"
                                              },
                                              "newStatusColor": "#63BE00"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง"),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลการเบิกเงิน")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public DisbursementReviewResponse reviewDisbursement(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId,
            @RequestBody DisbursementReviewRequest request) {
        return disbursementListService.reviewDisbursement(applicationId, installmentId, request);
    }

    // ===================== NEW ENDPOINTS for Disbursement Detail Pages =====================

    @GetMapping("/{applicationId}/installments/{installmentId}/detail")
    @Operation(
            summary = "รายละเอียดการเบิกเงินแบบเต็ม",
            description = "ดึงรายละเอียดการเบิกเงินพร้อมข้อมูลผู้ยื่นคำขอ หมวดค่าใช้จ่าย บัญชีธนาคาร และเอกสารประกอบ"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงรายละเอียดสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DisbursementFullDetailResponse.class),
                            examples = @ExampleObject(
                                    name = "Full Detail Response",
                                    value = """
                                            {
                                              "applicationId": 1,
                                              "disbursementPlanId": 1,
                                              "installmentId": 2,
                                              "applicationCode": "IPP-03-2568-003",
                                              "projectName": "โครงการ C",
                                              "installment": "งวด 2",
                                              "installmentNumber": 2,
                                              "requestedAmount": 125000.00,
                                              "requestDate": "2025-04-14",
                                              "status": { "en": "PENDING_REVIEW", "th": "รอตรวจสอบ" },
                                              "statusColor": "#EC920E",
                                              "applicantInfo": {
                                                "userId": 1,
                                                "displayName": "นายสมชาย ใจดี",
                                                "companyId": 1,
                                                "companyNameTh": "บริษัท ทดสอบ จำกัด",
                                                "companyNameEn": "Test Company Ltd.",
                                                "email": "test@example.com",
                                                "phoneNumber": "081-234-5678"
                                              },
                                              "expenseCategories": [
                                                {
                                                  "expenseCategoryId": 1,
                                                  "categoryName": "1. ค่าจ้างแรงงานในกระบวนการผลิต",
                                                  "subCategories": [
                                                    { "subCategoryId": 1, "itemName": "ค่าจ้างผู้เชี่ยวชาญ", "amount": 25000.00, "remark": "ค่าจ้าง IT" }
                                                  ],
                                                  "totalAmount": 25000.00
                                                }
                                              ],
                                              "bankAccountInfo": {
                                                "bankAccountId": 1,
                                                "bankName": "ธนาคารกรุงเทพ",
                                                "branchName": "สาขาสยามพารากอน",
                                                "accountNumber": "123-4-56789-0",
                                                "accountName": "บริษัท ทดสอบ จำกัด",
                                                "accountType": "ออมทรัพย์"
                                              },
                                              "documents": [
                                                {
                                                  "documentId": 1,
                                                  "documentType": "ใบเสร็จรับเงิน",
                                                  "fileName": "receipt_001.pdf",
                                                  "fileUrl": "https://storage.example.com/docs/receipt_001.pdf",
                                                  "fileSize": 102400,
                                                  "reviewStatus": { "en": "PENDING", "th": "รอตรวจสอบ" },
                                                  "reviewStatusColor": "#EC920E",
                                                  "reviewComment": null,
                                                  "canReview": true
                                                }
                                              ],
                                              "reviewerComment": null,
                                              "reviewedAt": null,
                                              "reviewerName": null,
                                              "canAction": true,
                                              "updatedAt": "2025-04-14T10:00:00"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลการเบิกเงิน")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public DisbursementFullDetailResponse getFullDetail(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId) {
        return disbursementListService.getFullDetail(applicationId, installmentId);
    }

    @GetMapping("/{applicationId}/installments/{installmentId}/review-page")
    @Operation(
            summary = "หน้าตรวจสอบการเบิกเงิน",
            description = "ดึงข้อมูลสำหรับหน้าตรวจสอบการเบิกเงิน รวมประวัติการตรวจสอบและตัวเลือกการดำเนินการ"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงข้อมูลหน้าตรวจสอบสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DisbursementReviewPageResponse.class),
                            examples = @ExampleObject(
                                    name = "Review Page Response",
                                    value = """
                                            {
                                              "detail": { "applicationId": 1, "..." : "..." },
                                              "reviewHistory": [
                                                {
                                                  "historyId": 1,
                                                  "status": { "en": "PENDING_REVIEW", "th": "รอตรวจสอบ" },
                                                  "statusColor": "#EC920E",
                                                  "comment": "ส่งเอกสารเบิกเงิน",
                                                  "actionBy": "นายสมชาย ใจดี",
                                                  "actionAt": "2025-04-14T10:00:00"
                                                }
                                              ],
                                              "availableActions": [
                                                { "value": "APPROVED", "label": "อนุมัติ", "color": "#63BE00", "requireComment": false },
                                                { "value": "PENDING_EX", "label": "รอหมายเลข EX", "color": "#364B96", "requireComment": false },
                                                { "value": "RETURNED_FOR_REVISION", "label": "ส่งกลับแก้ไข", "color": "#FF4A4B", "requireComment": true }
                                              ]
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลการเบิกเงิน")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public DisbursementReviewPageResponse getReviewPage(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId) {
        return disbursementListService.getReviewPage(applicationId, installmentId);
    }

    @PutMapping("/{applicationId}/installments/{installmentId}/documents/{documentId}/review")
    @Operation(
            summary = "ตรวจสอบเอกสารรายชิ้น",
            description = "ตรวจสอบและอัพเดทสถานะเอกสารแต่ละรายการ (อนุมัติ / ปฏิเสธ)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "บันทึกผลการตรวจสอบเอกสารสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DocumentReviewResponse.class),
                            examples = @ExampleObject(
                                    name = "Document Review Response",
                                    value = """
                                            {
                                              "success": true,
                                              "message": "บันทึกผลการตรวจสอบเอกสารเรียบร้อย",
                                              "documentId": 1,
                                              "newStatus": { "en": "APPROVED", "th": "อนุมัติ" },
                                              "newStatusColor": "#63BE00"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง"),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลเอกสาร")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public DocumentReviewResponse reviewDocument(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId,
            @Parameter(description = "รหัสเอกสาร") @PathVariable Long documentId,
            @RequestBody DocumentReviewRequest request) {
        return disbursementListService.reviewDocument(applicationId, installmentId, documentId, request);
    }

    @PutMapping("/{applicationId}/installments/{installmentId}/ex-number")
    @Operation(
            summary = "บันทึกหมายเลข EX",
            description = "บันทึกหมายเลข EX และวันที่อนุมัติสำหรับการเบิกเงิน"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "บันทึกหมายเลข EX สำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ExNumberResponse.class),
                            examples = @ExampleObject(
                                    name = "EX Number Response",
                                    value = """
                                            {
                                              "success": true,
                                              "message": "บันทึกหมายเลข EX เรียบร้อย",
                                              "exNumber": "EX-2568-001234",
                                              "newStatus": { "en": "APPROVED", "th": "อนุมัติ" },
                                              "newStatusColor": "#63BE00"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง"),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลการเบิกเงิน")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT })
    public ExNumberResponse saveExNumber(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId,
            @RequestBody ExNumberRequest request) {
        return disbursementListService.saveExNumber(applicationId, installmentId, request);
    }

    @GetMapping("/{applicationId}/installments/{installmentId}/receipt")
    @Operation(
            summary = "ข้อมูลใบเสร็จ",
            description = "ดึงข้อมูลใบเสร็จสำหรับการเบิกเงินที่อนุมัติแล้ว"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "ดึงข้อมูลใบเสร็จสำเร็จ",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ReceiptInfoResponse.class),
                            examples = @ExampleObject(
                                    name = "Receipt Info Response",
                                    value = """
                                            {
                                              "applicationId": 1,
                                              "installmentId": 2,
                                              "applicationCode": "IPP-03-2568-003",
                                              "projectName": "โครงการ C",
                                              "installment": "งวด 2",
                                              "installmentNumber": 2,
                                              "approvedAmount": 125000.00,
                                              "exNumber": "EX-2568-001234",
                                              "approvalDate": "2025-04-20",
                                              "bankAccountInfo": {
                                                "bankAccountId": 1,
                                                "bankName": "ธนาคารกรุงเทพ",
                                                "branchName": "สาขาสยามพารากอน",
                                                "accountNumber": "123-4-56789-0",
                                                "accountName": "บริษัท ทดสอบ จำกัด",
                                                "accountType": "ออมทรัพย์"
                                              },
                                              "status": { "en": "APPROVED", "th": "อนุมัติ" },
                                              "statusColor": "#63BE00",
                                              "receiptUrl": "https://storage.example.com/receipts/receipt_001.pdf"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "404", description = "ไม่พบข้อมูลการเบิกเงิน")
    })
    @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER, RoleConstants.UM_PROJECT_ASSISTANT,
            RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
            RoleConstants.UM_SUBCOMMITEE })
    public ReceiptInfoResponse getReceiptInfo(
            @Parameter(description = "รหัสใบสมัคร") @PathVariable Long applicationId,
            @Parameter(description = "รหัส Installment") @PathVariable Long installmentId) {
        return disbursementListService.getReceiptInfo(applicationId, installmentId);
    }

    // Schema class for Swagger documentation
    @Schema(description = "Page response for Disbursement List")
    private static class DisbursementListPageResponse extends org.springframework.data.domain.PageImpl<DisbursementListResponse> {
        public DisbursementListPageResponse() {
            super(java.util.Collections.emptyList());
        }
    }

}
