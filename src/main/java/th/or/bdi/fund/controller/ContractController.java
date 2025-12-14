package th.or.bdi.fund.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.contract.ContractService;
import th.or.bdi.fund.service.currentuser.CurrentUserService;
import th.or.bdi.fund.service.grantapplication.dto.GrantApplicationDto.GrantApplicationResponse;

@RestController
@RequestMapping("/api/v1/contracts")
@Tag(name = "User - Contracts", description = "จัดการการทำสัญญา")
@RequiredArgsConstructor
public class ContractController {

    private final CurrentUserService currentUserService;
    private final ContractService contractService;

    @GetMapping("")
    @Operation(summary = "ดูรายชื่อโครงการทุนที่อยู่ในขั้นตอนการทำสัญญา")
    @RequireRole({ RoleConstants.CUSTOMER })
    public Page<GrantApplicationResponse> getListOfSelectedScholarshipProjects(
            @ParameterObject Pageable pageable) {

        Long userId = currentUserService.getCurrentUserId();

        if (pageable.getSort().isEmpty()) {
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by("updatedAt").descending());
        }

        return contractService.getListOfContractingProcess(userId, pageable);
    }

    @GetMapping("/applications/{applicationId}")
    @Operation(summary = "ดูรายละเอียดของการทำสัญญา")
    @RequireRole({ RoleConstants.CUSTOMER })
    public GrantApplicationResponse getContractDetails(@PathVariable Long applicationId) {
        Long userId = currentUserService.getCurrentUserId();
        return null;
    }

}
