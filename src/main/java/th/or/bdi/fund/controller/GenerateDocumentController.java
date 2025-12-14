package th.or.bdi.fund.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.document.DocumentService;
import th.or.bdi.fund.util.ResponseHelper;

@RestController
@RequiredArgsConstructor
@Tag(name = "Generate Document", description = "สร้างเอกสาร")
public class GenerateDocumentController {

        private final DocumentService service;

        @GetMapping("/api/v1/documents/approval/grant-applications/{grantApplicationId}")
        @RequireRole({ RoleConstants.ADMINISTRATOR,
                        RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI,
                        RoleConstants.CUSTOMER
        })
        public ResponseEntity<byte[]> getApprovalDocument(
                        @RequestParam(name = "extension", defaultValue = "PDF") String extension,
                        @RequestParam(name = "download", defaultValue = "false") boolean download,
                        @PathVariable Long grantApplicationId) {
                byte[] content = service.getApprovalDocument(grantApplicationId, extension);

                if (extension.equals("PDF")) {
                        if (download) {
                                return ResponseHelper.ofFileAttachment(
                                                MediaType.APPLICATION_PDF,
                                                "approval_document.pdf",
                                                content);
                        }
                        return ResponseHelper.ofFile(
                                        MediaType.APPLICATION_PDF,
                                        "approval_document.pdf",
                                        content);
                } else {
                        if (download) {
                                return ResponseHelper.ofFileAttachment(
                                                MediaType.parseMediaType(
                                                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
                                                "approval_document.docx",
                                                content);
                        }
                        return ResponseHelper.ofFile(
                                        MediaType.parseMediaType(
                                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
                                        "approval_document.docx",
                                        content);
                }
        }

}
