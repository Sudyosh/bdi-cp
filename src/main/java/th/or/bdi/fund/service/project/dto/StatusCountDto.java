package th.or.bdi.fund.service.project.dto;

import lombok.Builder;
import lombok.Value;

public class StatusCountDto {

    @Value
    @Builder
    public static class StatusCountResponse {
        String label;
        String value;
        long count;
        String color;
    }
}
