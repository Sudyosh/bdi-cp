package th.or.bdi.fund.service.grantapplication.mapper;

import th.or.bdi.fund.entity.ApplicationDocumentJpa;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.ApplicationDocumentResponse;
import th.or.bdi.fund.service.project.mapper.ProjectDynamicFieldMapper;

public final class ApplicationDocumentMapper {
    private ApplicationDocumentMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static ApplicationDocumentResponse mapToResponse(ApplicationDocumentJpa document) {
        return ApplicationDocumentResponse.builder()
                .id(document.getId())
                .grantApplicationId(document.getGrantApplication().getId())
                .field(ProjectDynamicFieldMapper.mapToResponse(document.getField(), document.getFile()))
                .build();
    }

}
