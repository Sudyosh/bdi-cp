package th.or.bdi.fund.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.config.security.RequireRole;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.RoleConstants;
import th.or.bdi.fund.service.participant.ParticipantService;
import th.or.bdi.fund.service.participant.dto.ParticipantDto.ParticipantResponse;
import th.or.bdi.fund.service.participant.dto.ParticipantDto.ParticipantSearchRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/projects/{projectId}/participants")
@Tag(name = "Participants", description = "จัดการข้อมูลผู้เข้าร่วมโครงการ")
public class ParticipantController {

        private final ParticipantService participantService;

        @GetMapping("")
        @Operation(summary = "ดูข้อมูลผู้เข้าร่วมโครงการ")
        @RequireRole({ RoleConstants.ADMINISTRATOR, RoleConstants.UM_PROJECT_MANAGER,
                        RoleConstants.UM_PROJECT_ASSISTANT,
                        RoleConstants.UM_LEGAL_TEAM, RoleConstants.UM_DIRECTOR_OF_BDI, RoleConstants.UM_WORKING_GROUP,
                        RoleConstants.UM_SUBCOMMITEE, RoleConstants.CUSTOMER })
        public Page<ParticipantResponse> getParticipant(@PathVariable Integer projectId,
                        @RequestParam(required = false) ApplicationStatus.Status status,
                        @RequestParam(required = false) String search,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(defaultValue = "id") String sortBy,
                        @RequestParam(defaultValue = "asc") String sortDirection) {

                ParticipantSearchRequest request = ParticipantSearchRequest.builder()
                                .status(status)
                                .search(search)
                                .build();

                Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
                Pageable pageable = PageRequest.of(page, size, sort);

                return participantService.getParticipant(projectId, request, pageable);
        }

}
