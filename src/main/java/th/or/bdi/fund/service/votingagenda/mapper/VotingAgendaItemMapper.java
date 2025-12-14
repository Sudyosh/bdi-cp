package th.or.bdi.fund.service.votingagenda.mapper;

import java.util.Comparator;
import java.util.stream.Collectors;

import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.entity.VotingAgendaItemJpa;
import th.or.bdi.fund.service.admin.mapper.UserMapper;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaItemResponse;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemResponse;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemUpdateMeetingResolutionRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemUpdateRequest;

public class VotingAgendaItemMapper {
        private VotingAgendaItemMapper() {
                throw new IllegalStateException("Utility class");
        }

        public static VotingAgendaItemResponse mapToResponse(VotingAgendaItemJpa votingAgendaItem) {
                return VotingAgendaItemResponse.builder()
                                .votingAgendaItemId(votingAgendaItem.getId())
                                .title(votingAgendaItem.getTitle())
                                .description(votingAgendaItem.getDescription())
                                .meetingStartAt(votingAgendaItem.getMeetingStartAt())
                                .meetingEndAt(votingAgendaItem.getMeetingEndAt())
                                .status(new Language(votingAgendaItem.getStatus().name(),
                                                votingAgendaItem.getStatus().getDescription()))
                                .linkScoreSummary(votingAgendaItem.getLinkScoreSummary())
                                .meetingResolution(votingAgendaItem.getMeetingResolution())
                                .participants(votingAgendaItem.getDirectors().stream()
                                                .map(ua -> UserMapper.toResponse(ua.getUser()))
                                                .collect(Collectors.toList()))
                                .scoringCriteriaItems(votingAgendaItem.getScoringCriteriaItems().stream()
                                                .map(ScoringCriteriaItemMapper::mapToResponse)
                                                .sorted(Comparator.comparing(ScoringCriteriaItemResponse::getId))
                                                .collect(Collectors.toList()))
                                .createdAt(votingAgendaItem.getCreatedAt())
                                .updatedAt(votingAgendaItem.getUpdatedAt())
                                .build();
        }

        public static VotingAgendaItemResponse mapToResponseWaitingForMeeting(VotingAgendaItemJpa votingAgendaItem) {
                VotingAgendaItemResponse response = mapToResponse(votingAgendaItem);
                if (votingAgendaItem.isStatusAppointmentCompleted() || votingAgendaItem.isStatusPendingVoting()) {
                        response.setStatus(new Language(VotingAgendaStatus.WAITING_FOR_MEETING.name(),
                                        VotingAgendaStatus.WAITING_FOR_MEETING.getDescription()));
                }
                return response;
        }

        public static void applyToExisting(VotingAgendaItemJpa target, VotingAgendaItemUpdateRequest request) {
                if (target == null || request == null)
                        return;
                target.setTitle(request.getTitle());
                target.setMeetingStartAt(request.getMeetingStartAt());
                target.setMeetingEndAt(request.getMeetingEndAt());
                target.setDescription(request.getDescription());
        }

        public static void applyToExisting(VotingAgendaItemJpa target,
                        VotingAgendaItemUpdateMeetingResolutionRequest request) {
                if (target == null || request == null)
                        return;

                target.setFinalScore(request.isFinalScore());
                target.changeStatusToPendingCertification();
                target.setLinkScoreSummary(request.getLinkScoreSummary());
                target.setMeetingResolution(request.getMeetingResolution());

        }

}
