package th.or.bdi.fund.service.approvalletter.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;

public class ProjectApprovalResultDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectApprovalResultSearchRequest {
        private String projectName;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectCandidatesResponse {
        private GrantApplicationResponse grantApplication;
        private Long totalScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EsarabunRequest {
        private Long grantApplicationId;
        private String eSarabun;
        private LocalDateTime eSarabunDate;
        private Long approvalDocumentFileId;
    }
}
