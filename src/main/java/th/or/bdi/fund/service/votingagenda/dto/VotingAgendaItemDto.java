package th.or.bdi.fund.service.votingagenda.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.service.admin.dto.AdminDtos.UserResponse;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaItemResponse;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaParentRequest;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaParentUpdateRequest;

public class VotingAgendaItemDto {
    @Getter
    @Setter
    @Builder
    public static class VotingAgendaItemResponse {
        Long votingAgendaItemId;
        String title;
        String description;
        LocalDateTime meetingStartAt;
        LocalDateTime meetingEndAt;
        Language status;
        String linkScoreSummary;
        String meetingResolution;
        String suggestion;
        List<UserResponse> participants;
        List<ScoringCriteriaItemResponse> scoringCriteriaItems;
        LocalDateTime createdAt;
        LocalDateTime updatedAt;
    }

    @Value
    @Builder
    public static class VotingAgendaItemRequest {
        @NotBlank(message = "error.voting_agenda_item.title.required")
        @Size(max = 255, message = "error.voting_agenda_item.title.max")
        String title;

        @NotBlank(message = "error.voting_agenda_item.description.required")
        @Size(max = 2000, message = "error.voting_agenda_item.description.max")
        String description;

        @NotNull(message = "error.voting_agenda_item.meeting_start_at.required")
        @FutureOrPresent(message = "error.voting_agenda_item.meeting_start_at.future")
        LocalDateTime meetingStartAt;

        @NotNull(message = "error.voting_agenda_item.meeting_end_at.required")
        @FutureOrPresent(message = "error.voting_agenda_item.meeting_end_at.future")
        LocalDateTime meetingEndAt;

        @NotNull(message = "error.voting_agenda_item.meeting_participant_ids.required")
        List<Long> meetingParticipantIds;

        @NotNull(message = "error.voting_agenda_item.scoring_criteria_parents.required")
        List<ScoringCriteriaParentRequest> scoringCriteriaParents;
    }

    @Value
    @Builder
    public static class VotingAgendaItemScoreRequest {
        @NotNull(message = "error.grant_application_id.required")
        Long grantApplicationId;

        List<VotingAgendaItemScore> scoringCriteriaItems;

        @Size(max = 2000, message = "error.voting_agenda_item.suggestion.max")
        String suggestion;
    }

    @Value
    @Builder
    public static class VotingAgendaItemSearchRequest {
        @Size(max = 5, message = "error.voting_agenda_item.search.max")
        String search;

        VotingAgendaStatus status;

        Long userId;
    }

    @Value
    @Builder
    public static class VotingAgendaItemScore {
        @NotNull(message = "error.voting_agenda_item.scoring_criteria_item_id.required")
        Integer scoringCriteriaItemId;

        @NotNull(message = "error.voting_agenda_item.score.required")
        @Min(value = 0, message = "error.voting_agenda_item.score.min")
        @Max(value = 100, message = "error.voting_agenda_item.score.max")
        Double score;
    }

    @Value
    @Builder
    public static class VotingAgendaItemUpdateRequest {
        String title;
        LocalDateTime meetingStartAt;
        LocalDateTime meetingEndAt;
        String description;

        List<Long> meetingParticipantIds;

        List<ScoringCriteriaParentUpdateRequest> scoringCriteriaParents;

    }

    @Value
    @Builder
    public static class VotingAgendaItemUpdateMeetingResolutionRequest {
        String linkScoreSummary;
        String meetingResolution;
        boolean finalScore;
    }
}