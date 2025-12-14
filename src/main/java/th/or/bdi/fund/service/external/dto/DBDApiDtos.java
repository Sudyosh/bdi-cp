package th.or.bdi.fund.service.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO classes สำหรับ DBD API requests และ responses
 */
public class DBDApiDtos {

    /**
     * Response จาก validate token endpoint
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidateTokenResponse {
        @JsonProperty("Result")
        private String result;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileRequest {
        @JsonProperty("OrganizationJuristicID")
        private String organizationJuristicID;
    }

}