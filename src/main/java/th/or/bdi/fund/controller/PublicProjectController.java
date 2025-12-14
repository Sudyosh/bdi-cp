package th.or.bdi.fund.controller;

import java.time.LocalDateTime;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.service.project.ProjectManagementService;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectSearchRequest;

@RestController
@RequestMapping("/api/v1/public/projects")
@Tag(name = "Public Projects", description = "โครงการทุนที่เผยแพร่")
@RequiredArgsConstructor
public class PublicProjectController {
    private final ProjectManagementService useCase;

    @GetMapping
    @Operation(summary = "รายการโครงการทั้งหมด", description = "ค้นหาและแสดงรายการโครงการแบบแบ่งหน้า สามารถค้นหาด้วยชื่อโครงการได้")
    public Page<ProjectResponse> getAllProjects(
            @Parameter(description = "ชื่อโครงการ (ค้นหาในชื่อเต็มและชื่อย่อ)") @RequestParam(required = false) String projectName,
            @Parameter(description = "วันที่เริ่มต้นเปิดรับสมัคร") @RequestParam(required = false) LocalDateTime startDate,
            @Parameter(description = "วันที่สิ้นสุดเปิดรับสมัคร") @RequestParam(required = false) LocalDateTime endDate,
            @Parameter(description = "ประเภททุน") @RequestParam(required = false) Integer projectType,

            @ParameterObject Pageable pageable) {

        ProjectSearchRequest request = ProjectSearchRequest.builder()
                .projectName(projectName)
                .startDate(startDate)
                .endDate(endDate)
                .projectType(projectType)
                .build();

        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("createdAt").descending());
        }

        return useCase.search(request, pageable);
    }
}
