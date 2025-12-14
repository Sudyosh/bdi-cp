package th.or.bdi.fund.service.participant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.service.participant.dto.ParticipantDto.ParticipantResponse;
import th.or.bdi.fund.service.participant.dto.ParticipantDto.ParticipantSearchRequest;
import th.or.bdi.fund.service.participant.mapper.ParticipantMapper;
import th.or.bdi.fund.service.participant.spec.ParticipantSpec;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParticipantService {

    private final GrantApplicationRepository grantApplicationsRepository;
    private final ParticipantSpec participantSpec;

    public Page<ParticipantResponse> getParticipant(Integer projectId, ParticipantSearchRequest request,
            Pageable pageable) {

        Specification<GrantApplicationJpa> spec = participantSpec.searchParticipant(projectId, request);
        Page<GrantApplicationJpa> grantApplications = grantApplicationsRepository.findAll(spec, pageable);
        return grantApplications.map(ParticipantMapper::mapToResponse);
    }

}
