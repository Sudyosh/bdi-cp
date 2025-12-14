package th.or.bdi.fund.service.approvalletter.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.SignatureJpa;

public class SignOffApprovalLetterDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignOffApprovalLetterRequest {
        @NotBlank(message = "error.approval_letter.title.required")
        private String title;

        private String description;

        @NotNull(message = "error.approval_letter.file_id.required")
        private Long fileId;

        @Valid
        @NotNull(message = "error.approval_letter.signature.required")
        private SignatureRequest signature;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignatureRequest {
        @NotNull(message = "error.approval_letter.signature.signature_id.required")
        private Long signatureId;

        @NotNull(message = "error.approval_letter.signature.signed_date.required")
        private LocalDate signedDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignOffApprovalLetterUpdateRequest {
        private String title;
        private String description;
        private Long fileId;
        private SignatureRequest signature;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignOffApprovalLetterResponse {
        private Long id;
        private String title;
        private String description;
        private FileUploadJobJpa file;
        private SignatureResponse signature;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignatureResponse {
        private SignatureJpa signature;
        private LocalDate signedDate;
    }
}
