package th.or.bdi.fund.service.grantapplication.dto;

import lombok.Builder;
import lombok.Value;

public class DynamicFieldAnswerDto {

    private DynamicFieldAnswerDto() {
        throw new IllegalStateException("Utility class");
    }

    @Value
    @Builder
    public static class DynamicFieldAnswerRequest {
        private Long fieldId;
        private String answerText;
    }
}
