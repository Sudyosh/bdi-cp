package th.or.bdi.fund.service.grantapplication.mapper;

import th.or.bdi.fund.entity.ApplicationFormAnswersJpa;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.DynamicFieldAnswerResponse;

public final class DynamicFieldAnswerMapper {

    private DynamicFieldAnswerMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static DynamicFieldAnswerResponse mapToResponse(ApplicationFormAnswersJpa answer) {
        return DynamicFieldAnswerResponse.builder()
                .id(answer.getId())
                .fieldId(answer.getField().getId())
                .fieldName(answer.getField().getFieldName())
                .fieldLabel(answer.getField().getFieldLabel())
                .fieldType(answer.getField().getFieldType())
                .answerText(answer.getAnswerText())
                .build();
    }

}
