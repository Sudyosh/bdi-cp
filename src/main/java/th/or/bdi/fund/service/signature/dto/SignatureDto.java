package th.or.bdi.fund.service.signature.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import th.or.bdi.fund.entity.FileUploadJobJpa;
import th.or.bdi.fund.entity.SignatureJpa.SignatureType;

public class SignatureDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignatureRequest {
        @NotNull(message = "error.signature.type.required")
        private SignatureType signatureType;

        @NotNull(message = "error.signature.file_id.required")
        private Long fileId;

        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignatureUpdateRequest {
        private Long fileId;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SignatureResponse {
        private Long id;
        private SignatureType signatureType;
        private Long ownerId;
        private String ownerName;
        private FileUploadJobJpa file;
        private String description;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}

