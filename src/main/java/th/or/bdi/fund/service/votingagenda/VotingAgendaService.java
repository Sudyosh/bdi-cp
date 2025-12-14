package th.or.bdi.fund.service.votingagenda;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import th.or.bdi.fund.domain.valueobject.ApplicationStatus;
import th.or.bdi.fund.domain.valueobject.CertifyStatus;
import th.or.bdi.fund.domain.valueobject.CriteriaLevel;
import th.or.bdi.fund.domain.valueobject.Language;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;
import th.or.bdi.fund.entity.BDIUserJpa;
import th.or.bdi.fund.entity.GrantApplicationJpa;
import th.or.bdi.fund.entity.GrantApplicationScoreJpa;
import th.or.bdi.fund.entity.ProjectJpa;
import th.or.bdi.fund.entity.ScoringCriteriaItemJpa;
import th.or.bdi.fund.entity.VotingAgendaItemJpa;
import th.or.bdi.fund.entity.VotingAgendaItemUserJpa;
import th.or.bdi.fund.exception.base.BaseBadRequestException;
import th.or.bdi.fund.exception.base.BaseNotFoundException;
import th.or.bdi.fund.repository.GrantApplicationRepository;
import th.or.bdi.fund.repository.GrantApplicationScoreRepository;
import th.or.bdi.fund.repository.ProjectRepository;
import th.or.bdi.fund.repository.ScoringCriteriaItemRepository;
import th.or.bdi.fund.repository.UserRepository;
import th.or.bdi.fund.repository.VotingAgendaItemRepository;
import th.or.bdi.fund.repository.VotingAgendaItemUserRepository;
import th.or.bdi.fund.service.grantapplication.ApplicationManagementService;
import th.or.bdi.fund.service.project.dto.ProjectDtos.ProjectResponse;
import th.or.bdi.fund.service.project.dto.StatusCountDto.StatusCountResponse;
import th.or.bdi.fund.service.project.mapper.ProjectMapper;
import th.or.bdi.fund.service.votingagenda.dto.GrantApplicationScoreDto.FlatScore;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaItemRequest;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaItemUpdateRequest;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaParentRequest;
import th.or.bdi.fund.service.votingagenda.dto.ScoringCriteriaItemDto.ScoringCriteriaParentUpdateRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaGroupDto.VotingAgendaParticipantSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaGroupDto.VotingAgendaProjectSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemResponse;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemScoreRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemSearchRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemUpdateMeetingResolutionRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaItemDto.VotingAgendaItemUpdateRequest;
import th.or.bdi.fund.service.votingagenda.dto.VotingAgendaParticipantsScoresResponse;
import th.or.bdi.fund.service.votingagenda.mapper.GrantApplicationScoreMapper;
import th.or.bdi.fund.service.votingagenda.mapper.VotingAgendaItemMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class VotingAgendaService {
        private final VotingAgendaItemRepository votingAgendaItemRepo;
        private final UserRepository userRepo;
        private final GrantApplicationRepository grantApplicationRepo;
        private final GrantApplicationScoreRepository grantApplicationScoreRepo;
        private final VotingAgendaSpec votingAgendaSpec;
        private final ProjectRepository projectRepo;
        private final ScoringCriteriaItemRepository scoringCriteriaItemRepository;
        private final ApplicationManagementService applicationManagementService;
        private final VotingAgendaItemUserRepository votingAgendaItemUserRepo;

        public void createVotingAgendaItem(Integer projectId, VotingAgendaItemRequest request) {
                ProjectJpa project = projectRepo.findById(projectId)
                                .orElseThrow(() -> new BaseNotFoundException("error.project.notfound", projectId));

                if (project.isVotingAgendaStatusCertificationCompleted()) {
                        throw new BaseBadRequestException("error.voting_agenda_item.status.certification_completed");
                }

                VotingAgendaItemJpa votingAgendaItem = new VotingAgendaItemJpa(project, request.getTitle(),
                                request.getDescription(),
                                request.getMeetingStartAt(), request.getMeetingEndAt());

                addUser(request, votingAgendaItem);
                addScoringCriteriaGroup(request.getScoringCriteriaParents(), votingAgendaItem);

                votingAgendaItem.changeStatusToAppointmentCompleted();
                votingAgendaItemRepo.save(votingAgendaItem);
        }

        public void updateVotingAgendaItem(Integer projectId, Long votingAgendaItemId,
                        VotingAgendaItemUpdateRequest request) {
                VotingAgendaItemJpa votingAgendaItem = votingAgendaItemRepo
                                .findById(votingAgendaItemId)
                                .orElseThrow(() -> new BaseNotFoundException("error.voting_agenda_item.notfound",
                                                votingAgendaItemId, projectId));
                VotingAgendaItemMapper.applyToExisting(votingAgendaItem, request);

                updateScoringCriteriaGroup(request.getScoringCriteriaParents(), votingAgendaItem);

                updateUser(request.getMeetingParticipantIds(), votingAgendaItem);

                votingAgendaItemRepo.save(votingAgendaItem);
        }

        public void updateMeetingResolution(Integer projectId, Long votingAgendaItemId,
                        VotingAgendaItemUpdateMeetingResolutionRequest request) {
                VotingAgendaItemJpa votingAgendaItem = votingAgendaItemRepo
                                .findById(votingAgendaItemId)
                                .orElseThrow(() -> new BaseNotFoundException("error.voting_agenda_item.notfound",
                                                votingAgendaItemId, projectId));
                log.info("final score: {}", request.isFinalScore());
                VotingAgendaItemMapper.applyToExisting(votingAgendaItem, request);

                votingAgendaItemRepo.save(votingAgendaItem);
        }

        public Page<VotingAgendaItemResponse> searchVotingAgendaItems(VotingAgendaItemSearchRequest request,
                        Pageable pageable) {
                Specification<VotingAgendaItemJpa> spec = votingAgendaSpec.searchVotingAgendaItems(request);
                Page<VotingAgendaItemJpa> votingAgendaItems = votingAgendaItemRepo.findAll(spec, pageable);
                return votingAgendaItems.map(VotingAgendaItemMapper::mapToResponseWaitingForMeeting);
        }

        public List<StatusCountResponse> getVotingAgendaItemsStatusCounts(Long userId) {
                Specification<VotingAgendaItemJpa> spec = votingAgendaSpec
                                .countByStatusAndUserId(VotingAgendaStatus.PENDING_VOTING, userId);
                long pendingVotingCount = votingAgendaItemRepo.count(spec);

                spec = votingAgendaSpec.countByStatusAndUserId(VotingAgendaStatus.APPOINTMENT_COMPLETED,
                                userId);
                long appointmentCompletedCount = votingAgendaItemRepo.count(spec);

                spec = votingAgendaSpec.countByStatusAndUserId(VotingAgendaStatus.PENDING_CERTIFICATION,
                                userId);
                long pendingCertificationCount = votingAgendaItemRepo.count(spec);

                spec = votingAgendaSpec.countByStatusAndUserId(VotingAgendaStatus.CERTIFICATION_COMPLETED,
                                userId);
                long certificationCompletedCount = votingAgendaItemRepo.count(spec);

                spec = votingAgendaSpec.countByStatusAndUserId(VotingAgendaStatus.CANCELLED,
                                userId);
                long cancelledCount = votingAgendaItemRepo.count(spec);

                spec = votingAgendaSpec.countByStatusAndUserId(VotingAgendaStatus.NOT_CERTIFIED,
                                userId);
                long notCertifiedCount = votingAgendaItemRepo.count(spec);

                long waitingForMeetingCount = appointmentCompletedCount + pendingVotingCount;

                long totalCount = waitingForMeetingCount + pendingCertificationCount + certificationCompletedCount
                                + cancelledCount + notCertifiedCount;

                return List.of(
                                StatusCountResponse.builder()
                                                .label("ทั้งหมด")
                                                .value("ALL")
                                                .count(totalCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.WAITING_FOR_MEETING.getDescription())
                                                .value(VotingAgendaStatus.WAITING_FOR_MEETING.name())
                                                .count(waitingForMeetingCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.PENDING_CERTIFICATION.getDescription())
                                                .value(VotingAgendaStatus.PENDING_CERTIFICATION.name())
                                                .count(pendingCertificationCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.CERTIFICATION_COMPLETED.getDescription())
                                                .value(VotingAgendaStatus.CERTIFICATION_COMPLETED.name())
                                                .count(certificationCompletedCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.NOT_CERTIFIED.getDescription())
                                                .value(VotingAgendaStatus.NOT_CERTIFIED.name())
                                                .count(notCertifiedCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.CANCELLED.getDescription())
                                                .value(VotingAgendaStatus.CANCELLED.name())
                                                .count(cancelledCount)
                                                .build());
        }

        public Page<ProjectResponse> searchProject(VotingAgendaProjectSearchRequest request, Pageable pageable) {
                Specification<ProjectJpa> spec = votingAgendaSpec.searchProjects(request);
                Page<ProjectJpa> projects = projectRepo.findAll(spec, pageable);
                return projects.map(ProjectMapper::mapToResponse);
        }

        public List<StatusCountResponse> countByStatus() {
                long meetingCompletedCount = projectRepo
                                .countByVotingAgendaStatus(VotingAgendaStatus.APPOINTMENT_COMPLETED);
                long pendingVotingCount = projectRepo.countByVotingAgendaStatus(VotingAgendaStatus.PENDING_VOTING);
                long pendingCertificationCount = projectRepo
                                .countByVotingAgendaStatus(VotingAgendaStatus.PENDING_CERTIFICATION);
                long certificationCompletedCount = projectRepo
                                .countByVotingAgendaStatus(VotingAgendaStatus.CERTIFICATION_COMPLETED);
                long pendingMeetingCount = projectRepo
                                .countByVotingAgendaStatus(VotingAgendaStatus.WAITING_FOR_APPOINTMENT);
                long cancelledCount = projectRepo.countByVotingAgendaStatus(VotingAgendaStatus.CANCELLED);
                long totalCount = meetingCompletedCount + pendingVotingCount + pendingCertificationCount
                                + certificationCompletedCount + pendingMeetingCount + cancelledCount;
                return List.of(
                                StatusCountResponse.builder()
                                                .label("ทั้งหมด")
                                                .value("ALL")
                                                .count(totalCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.APPOINTMENT_COMPLETED.getDescription())
                                                .value(VotingAgendaStatus.APPOINTMENT_COMPLETED.name())
                                                .count(meetingCompletedCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.PENDING_VOTING.getDescription())
                                                .value(VotingAgendaStatus.PENDING_VOTING.name())
                                                .count(pendingVotingCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.PENDING_CERTIFICATION.getDescription())
                                                .value(VotingAgendaStatus.PENDING_CERTIFICATION.name())
                                                .count(pendingCertificationCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.CERTIFICATION_COMPLETED.getDescription())
                                                .value(VotingAgendaStatus.CERTIFICATION_COMPLETED.name())
                                                .count(certificationCompletedCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.WAITING_FOR_APPOINTMENT.getDescription())
                                                .value(VotingAgendaStatus.WAITING_FOR_APPOINTMENT.name())
                                                .count(pendingMeetingCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(VotingAgendaStatus.CANCELLED.getDescription())
                                                .value(VotingAgendaStatus.CANCELLED.name())
                                                .count(cancelledCount)
                                                .build());
        }

        public List<StatusCountResponse> getParticipantsStatusCounts(Integer projectId) {
                long countByStatusPendingReview = grantApplicationRepo
                                .countByProjectIdAndStatus(projectId, ApplicationStatus.Status.PENDING_REVIEW);
                long countByStatusDocumentsCompleted = grantApplicationRepo
                                .countByProjectIdAndStatus(projectId, ApplicationStatus.Status.DOCUMENTS_COMPLETED);
                long countByStatusReturnedForRevision = grantApplicationRepo
                                .countByProjectIdAndStatus(projectId, ApplicationStatus.Status.RETURNED_FOR_REVISION);
                long countByStatusInconsistentAttributes = grantApplicationRepo
                                .countByProjectIdAndStatus(projectId, ApplicationStatus.Status.INCONSISTENT_ATTRIBUTES);
                long countByStatusConfirmWithdrawal = grantApplicationRepo
                                .countByProjectIdAndStatus(projectId, ApplicationStatus.Status.CONFIRM_WITHDRAWAL);
                long countByStatusWithdrawn = grantApplicationRepo.countByProjectIdAndStatus(projectId,
                                ApplicationStatus.Status.WITHDRAWN);
                long countByStatusDeleted = grantApplicationRepo.countByProjectIdAndStatus(projectId,
                                ApplicationStatus.Status.DELETED);
                long totalCount = countByStatusPendingReview + countByStatusDocumentsCompleted
                                + countByStatusReturnedForRevision + countByStatusInconsistentAttributes
                                + countByStatusConfirmWithdrawal + countByStatusWithdrawn;

                return List.of(
                                StatusCountResponse.builder()
                                                .label("ทั้งหมด")
                                                .value("ALL")
                                                .count(totalCount)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.PENDING_REVIEW.getDescription())
                                                .value(ApplicationStatus.Status.PENDING_REVIEW.name())
                                                .count(countByStatusPendingReview)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.DOCUMENTS_COMPLETED.getDescription())
                                                .value(ApplicationStatus.Status.DOCUMENTS_COMPLETED.name())
                                                .count(countByStatusDocumentsCompleted)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.RETURNED_FOR_REVISION.getDescription())
                                                .value(ApplicationStatus.Status.RETURNED_FOR_REVISION.name())
                                                .count(countByStatusReturnedForRevision)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.INCONSISTENT_ATTRIBUTES
                                                                .getDescription())
                                                .value(ApplicationStatus.Status.INCONSISTENT_ATTRIBUTES.name())
                                                .count(countByStatusInconsistentAttributes)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.CONFIRM_WITHDRAWAL.getDescription())
                                                .value(ApplicationStatus.Status.CONFIRM_WITHDRAWAL.name())
                                                .count(countByStatusConfirmWithdrawal)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.WITHDRAWN.getDescription())
                                                .value(ApplicationStatus.Status.WITHDRAWN.name())
                                                .count(countByStatusWithdrawn)
                                                .build(),
                                StatusCountResponse.builder()
                                                .label(ApplicationStatus.Status.DELETED.getDescription())
                                                .value(ApplicationStatus.Status.DELETED.name())
                                                .count(countByStatusDeleted)
                                                .build());
        }

        public List<VotingAgendaItemResponse> getVotingAgendaItems(Integer projectId) {
                List<VotingAgendaItemJpa> votingAgendaItems = votingAgendaItemRepo.findByProjectId(projectId);

                return votingAgendaItems.stream()
                                .map(VotingAgendaItemMapper::mapToResponse)
                                .collect(Collectors.toList());
        }

        public Page<VotingAgendaParticipantsScoresResponse> getParticipantsScores(
                        Integer projectId,
                        VotingAgendaParticipantSearchRequest request, Pageable pageable) {
                CriteriaLevel criteriaLevel = CriteriaLevel.fromString(request.getCriteria());

                Specification<GrantApplicationJpa> spec = votingAgendaSpec.searchParticipants(projectId, request);
                Page<GrantApplicationJpa> applications = grantApplicationRepo.findAll(spec, pageable);

                List<ScoringCriteriaItemJpa> criterias = new ArrayList<>();
                Map<Integer, Set<Integer>> parentToChildrenIds = new LinkedHashMap<>();

                if (criteriaLevel == CriteriaLevel.PARENT) {
                        List<ScoringCriteriaItemJpa> parentCriterias = scoringCriteriaItemRepository
                                        .findParentItemsWithChildrenByProject_Id(projectId);
                        criterias.addAll(parentCriterias);

                        // Create mapping from parent id to children ids
                        for (ScoringCriteriaItemJpa parent : parentCriterias) {
                                Set<Integer> childrenIds = parent.getChildren().stream()
                                                .map(ScoringCriteriaItemJpa::getId)
                                                .collect(Collectors.toSet());
                                parentToChildrenIds.put(parent.getId(), childrenIds);
                        }
                } else {
                        criterias.addAll(this.getSubCriteria(projectId));
                }

                Map<Integer, String> criteriaIdToOrder = getCriteriaIdToOrder(criterias);

                List<FlatScore> flat = this.getFlatScores(projectId);

                Map<Long, List<FlatScore>> byApp = groupFlatScoreByGrantApplicationId(flat);

                return applications.map(app -> {
                        // Pre-fill with zeros for all criteria
                        Map<String, Double> scoresMap = new LinkedHashMap<>();
                        fillScoresMapWithZero(scoresMap, criterias);

                        List<FlatScore> grantApplicationScores = byApp
                                        .getOrDefault(app.getId(), java.util.Collections.emptyList());

                        double total = 0.0;

                        if (criteriaLevel == CriteriaLevel.PARENT) {
                                // For parent mode: aggregate children scores for each parent
                                for (ScoringCriteriaItemJpa parent : criterias) {
                                        Set<Integer> childrenIds = parentToChildrenIds.get(parent.getId());

                                        // Sum scores of all children of this parent
                                        double parentScore = grantApplicationScores.stream()
                                                        .filter(s -> childrenIds.contains(s.getScoringCriteriaItemId()))
                                                        .mapToDouble(s -> s.getScore() == null ? 0.0 : s.getScore())
                                                        .sum();

                                        String order = parent.getOrderOfCriteria();
                                        scoresMap.put(order, parentScore);
                                        total += parentScore;
                                }
                        } else {
                                // For children mode: map each score directly
                                for (var s : grantApplicationScores) {
                                        String order = criteriaIdToOrder.get(s.getScoringCriteriaItemId());
                                        // if order is null, skip
                                        if (order != null) {
                                                // eg. {"1.1": 10, "1.2": 20}
                                                scoresMap.put(order, s.getScore() == null ? 0.0 : s.getScore());
                                                total += s.getScore() == null ? 0.0 : s.getScore();
                                        }
                                }
                        }

                        Language projectGrantName = applicationManagementService.getProjectGrantName(app);

                        return GrantApplicationScoreMapper.mapToVotingAgendaParticipantsScoresResponse(app, scoresMap,
                                        total, projectGrantName);
                });
        }

        public VotingAgendaItemResponse getVotingAgendaItem(Integer projectId, Long votingAgendaItemId) {
                VotingAgendaItemJpa votingAgendaItem = votingAgendaItemRepo
                                .findByIdAndProject_Id(votingAgendaItemId, projectId)
                                .orElseThrow(() -> new BaseNotFoundException("error.voting_agenda_item.notfound",
                                                votingAgendaItemId, projectId));

                return VotingAgendaItemMapper.mapToResponse(votingAgendaItem);
        }

        public void cancelVotingAgendaItem(Integer projectId, Long votingAgendaItemId) {
                VotingAgendaItemJpa votingAgendaItem = votingAgendaItemRepo
                                .findByIdAndProject_Id(votingAgendaItemId, projectId)
                                .orElseThrow(() -> new BaseNotFoundException("error.voting_agenda_item.notfound",
                                                votingAgendaItemId, projectId));
                votingAgendaItem.changeStatusToCancelled();
                votingAgendaItemRepo.save(votingAgendaItem);
        }

        public void updateScoreVotingAgendaItem(Integer projectId, Long votingAgendaItemId,
                        VotingAgendaItemScoreRequest request) {
                VotingAgendaItemJpa votingAgendaItem = votingAgendaItemRepo
                                .findByIdAndProject_Id(votingAgendaItemId, projectId)
                                .orElseThrow(() -> new BaseNotFoundException("error.voting_agenda_item.notfound",
                                                votingAgendaItemId, projectId));

                if (votingAgendaItem.isStatusCertificationCompleted()) {
                        throw new BaseBadRequestException("error.voting_agenda_item.status.certification_completed");
                }

                java.util.Map<Integer, ScoringCriteriaItemJpa> itemById = votingAgendaItem.getScoringCriteriaItems()
                                .stream()
                                .collect(Collectors.toMap(ScoringCriteriaItemJpa::getId, i -> i));

                GrantApplicationJpa grantApplication = grantApplicationRepo
                                .findById(request.getGrantApplicationId())
                                .orElseThrow(() -> new BaseNotFoundException("error.grant_application.notfound",
                                                request.getGrantApplicationId()));

                grantApplication.setSuggestion(request.getSuggestion());

                request.getScoringCriteriaItems().forEach(scoringCriteriaItem -> {
                        ScoringCriteriaItemJpa scoringCriteriaItemJpa = itemById.get(
                                        scoringCriteriaItem.getScoringCriteriaItemId());
                        if (scoringCriteriaItemJpa == null) {
                                throw new BaseNotFoundException("error.scoring_criteria_item.notfound",
                                                scoringCriteriaItem.getScoringCriteriaItemId());
                        }

                        if (scoringCriteriaItemJpa.getMaxScore() < scoringCriteriaItem.getScore()) {
                                throw new BaseBadRequestException(
                                                "error.voting_agenda_item.actual_score.less_than_max");
                        }

                        // ค้นหาคะแนนที่เคยลงมาก่อนหน้านี้
                        GrantApplicationScoreJpa existingScore = grantApplicationScoreRepo
                                        .findByScoringCriteriaItem_IdAndGrantApplication_Id(
                                                        scoringCriteriaItemJpa.getId(), grantApplication.getId())
                                        .orElse(null);
                        if (existingScore != null) {
                                existingScore.setScore(scoringCriteriaItem.getScore());
                                grantApplicationScoreRepo.save(existingScore);
                        } else {
                                GrantApplicationScoreJpa grantApplicationScore = new GrantApplicationScoreJpa();
                                grantApplicationScore.setGrantApplication(grantApplication);
                                grantApplicationScore.setScoringCriteriaItem(scoringCriteriaItemJpa);
                                grantApplicationScore.setVotingAgendaItem(votingAgendaItem);
                                grantApplicationScore.setScore(scoringCriteriaItem.getScore());
                                scoringCriteriaItemJpa.getGrantApplicationScores().add(grantApplicationScore);
                        }
                });

                votingAgendaItemRepo.save(votingAgendaItem);
        }

        public void certifyVotingAgendaResult(Long votingAgendaItemId, Long userId) {
                VotingAgendaItemJpa votingAgendaItem = votingAgendaItemRepo
                                .findByIdAndDirectors_UserId(votingAgendaItemId, userId)
                                .orElseThrow(() -> new BaseNotFoundException(
                                                "error.voting_agenda_item.notfound_director",
                                                votingAgendaItemId, userId));

                if (!votingAgendaItem.isStatusPendingCertification()) {
                        throw new BaseBadRequestException("error.voting_agenda_item.status.not_pending_certification");
                }

                VotingAgendaItemUserJpa votingAgendaItemUser = votingAgendaItemUserRepo
                                .findByVotingAgendaItem_IdAndUser_Id(votingAgendaItemId, userId)
                                .orElseThrow(() -> new BaseNotFoundException("error.voting_agenda_item_user.notfound",
                                                votingAgendaItemId, userId));
                votingAgendaItemUser.setStatus(CertifyStatus.CERTIFICATION_COMPLETED);
                votingAgendaItemUserRepo.save(votingAgendaItemUser);

                if (votingAgendaItem.isAllDirectorsCertificationCompleted()) {
                        votingAgendaItem.changeStatusToCertificationCompleted();
                        votingAgendaItemRepo.save(votingAgendaItem);
                }

        }

        /**
         * Job: เปลี่ยนสถานะจาก APPOINTMENT_COMPLETED เป็น PENDING_VOTING
         * เงื่อนไข: ต้องเป็น status APPOINTMENT_COMPLETED และ meetingStartAt <=
         * current time
         */
        @Transactional
        public void jobChangeStatusToPendingVoting() {
                List<VotingAgendaItemJpa> votingAgendaItems = votingAgendaItemRepo
                                .findByStatusAndMeetingStartAtBefore(VotingAgendaStatus.APPOINTMENT_COMPLETED,
                                                LocalDateTime.now());

                log.info("Found {} voting agenda items to change status to pending voting",
                                votingAgendaItems.size());
                votingAgendaItems.forEach(votingAgendaItem -> {
                        // Fetch project และ votingAgendaItems collection เพื่อหลีกเลี่ยง
                        // LazyInitializationException
                        votingAgendaItem.getProject().getVotingAgendaItems().size(); // Force fetch collection

                        log.info("Processing voting agenda item: {}", votingAgendaItem.getId());
                        votingAgendaItem.changeStatusToPendingVoting();
                        votingAgendaItemRepo.save(votingAgendaItem);
                });
        }

        /**
         * Job: เปลี่ยนสถานะจาก PENDING_CERTIFICATION เป็น CERTIFICATION_COMPLETED
         * เงื่อนไข: ต้องเป็น status PENDING_CERTIFICATION และ certificationDueDate <=
         * current time
         */
        @Transactional
        public void jobChangeStatusToCertificationCompleted() {
                List<VotingAgendaItemJpa> votingAgendaItems = votingAgendaItemRepo
                                .findByStatusAndCertificationDueDateBefore(VotingAgendaStatus.PENDING_CERTIFICATION,
                                                LocalDateTime.now());

                log.info("Found {} voting agenda items to change status to certification completed",
                                votingAgendaItems.size());
                votingAgendaItems.forEach(votingAgendaItem -> {
                        log.info("Processing voting agenda item: {}", votingAgendaItem.getId());
                        // Fetch project และ votingAgendaItems collection เพื่อหลีกเลี่ยง
                        // LazyInitializationException
                        votingAgendaItem.getProject().getVotingAgendaItems().size(); // Force fetch collection

                        // แก้ไขข้อมูลสถานะกรรมการแต่ละคนเป็น CERTIFICATION_COMPLETED ถ้าเป็น
                        // PENDING_CERTIFICATION
                        votingAgendaItem.getDirectors().forEach(director -> {
                                if (director.getStatus() == CertifyStatus.PENDING_CERTIFICATION) {
                                        director.setStatus(CertifyStatus.CERTIFICATION_COMPLETED);
                                }
                        });
                        if (votingAgendaItem.isDirectorApprovedMoreThanHalf()) {
                                log.info("Director approved more than half: {}",
                                                votingAgendaItem.isDirectorApprovedMoreThanHalf());
                                votingAgendaItem.changeStatusToCertificationCompleted();
                        }
                        votingAgendaItemRepo.save(votingAgendaItem);
                });
        }

        private void addScoringCriteriaGroup(List<ScoringCriteriaParentRequest> scoreCriteriaItemsRequest,
                        VotingAgendaItemJpa votingAgendaItem) {
                for (int parentIndex = 0; parentIndex < scoreCriteriaItemsRequest.size(); parentIndex++) {
                        var scoringCriteriaParentRequest = scoreCriteriaItemsRequest.get(parentIndex);

                        ScoringCriteriaItemJpa scoringCriteriaParent = new ScoringCriteriaItemJpa();
                        String parentOrder = String.valueOf(parentIndex + 1);
                        scoringCriteriaParent.setName(scoringCriteriaParentRequest.getName());
                        scoringCriteriaParent.setVotingAgendaItem(votingAgendaItem);
                        scoringCriteriaParent.setOrderOfCriteria(parentOrder);

                        var children = scoringCriteriaParentRequest.getScoringCriteriaItems();
                        for (int childIndex = 0; childIndex < children.size(); childIndex++) {
                                var scoringCriteriaItemRequest = children.get(childIndex);
                                String childOrder = parentOrder + "." + (childIndex + 1);
                                addScoringCriteriaItem(scoringCriteriaItemRequest, scoringCriteriaParent,
                                                votingAgendaItem, childOrder);
                        }

                        scoringCriteriaParent.countMaxScore();

                        votingAgendaItem.getScoringCriteriaItems().add(scoringCriteriaParent);
                }
        }

        private void addScoringCriteriaItem(ScoringCriteriaItemRequest scoringCriteriaItemRequest,
                        ScoringCriteriaItemJpa scoringCriteriaParent, VotingAgendaItemJpa votingAgendaItem,
                        String orderOfCriteria) {
                ScoringCriteriaItemJpa scoringCriteriaItem = new ScoringCriteriaItemJpa();
                scoringCriteriaItem.setName(scoringCriteriaItemRequest.getName());
                scoringCriteriaItem.setMaxScore(scoringCriteriaItemRequest.getMaxScore());
                scoringCriteriaItem.setOrderOfCriteria(orderOfCriteria);
                scoringCriteriaItem.setParent(scoringCriteriaParent);
                scoringCriteriaItem.setVotingAgendaItem(votingAgendaItem);
                scoringCriteriaParent.getChildren().add(scoringCriteriaItem);
        }

        private void updateScoringCriteriaGroup(List<ScoringCriteriaParentUpdateRequest> scoreCriteriaItemsRequest,
                        VotingAgendaItemJpa votingAgendaItem) {
                // สร้าง Set ของ parent IDs ที่ส่งมาใน request
                Set<Integer> requestedParentIds = scoreCriteriaItemsRequest.stream()
                                .map(ScoringCriteriaParentUpdateRequest::getId)
                                .filter(id -> id != null)
                                .collect(Collectors.toSet());

                // ลบ parent items ที่ไม่อยู่ใน request (orphanRemoval จะลบ children อัตโนมัติ)
                votingAgendaItem.getScoringCriteriaItems().removeIf(
                                item -> item.getParent() == null && !requestedParentIds.contains(item.getId()));

                // อัปเดตหรือเพิ่ม parent items
                for (int parentIndex = 0; parentIndex < scoreCriteriaItemsRequest.size(); parentIndex++) {
                        var scoringCriteriaParentRequest = scoreCriteriaItemsRequest.get(parentIndex);
                        String parentOrder = String.valueOf(parentIndex + 1);
                        ScoringCriteriaItemJpa scoringCriteriaParent = null;
                        boolean isNew = false;

                        if (scoringCriteriaParentRequest.getId() == null) {
                                // สร้างใหม่
                                scoringCriteriaParent = new ScoringCriteriaItemJpa();
                                isNew = true;
                        } else {
                                // ของเดิม - หาจาก collection หรือ repository
                                scoringCriteriaParent = votingAgendaItem.getScoringCriteriaItems().stream()
                                                .filter(item -> item.getId() != null
                                                                && item.getId().equals(
                                                                                scoringCriteriaParentRequest.getId())
                                                                && item.getParent() == null)
                                                .findFirst()
                                                .orElseGet(() -> scoringCriteriaItemRepository
                                                                .findById(scoringCriteriaParentRequest.getId())
                                                                .orElseThrow(() -> new BaseNotFoundException(
                                                                                "error.scoring_criteria_item.notfound",
                                                                                scoringCriteriaParentRequest.getId())));
                        }

                        // อัปเดตข้อมูล parent
                        scoringCriteriaParent.setVotingAgendaItem(votingAgendaItem);
                        scoringCriteriaParent.setName(scoringCriteriaParentRequest.getName());
                        scoringCriteriaParent.setOrderOfCriteria(parentOrder);

                        // จัดการ children
                        updateScoringCriteriaChildren(scoringCriteriaParentRequest.getScoringCriteriaItems(),
                                        scoringCriteriaParent, votingAgendaItem, parentOrder);

                        scoringCriteriaParent.countMaxScore();

                        // เพิ่มเข้า collection เฉพาะกรณีที่สร้างใหม่
                        if (isNew) {
                                votingAgendaItem.getScoringCriteriaItems().add(scoringCriteriaParent);
                        }
                }
        }

        private void updateScoringCriteriaChildren(List<ScoringCriteriaItemUpdateRequest> childrenRequest,
                        ScoringCriteriaItemJpa scoringCriteriaParent, VotingAgendaItemJpa votingAgendaItem,
                        String parentOrder) {
                // สร้าง Set ของ child IDs ที่ส่งมาใน request
                Set<Integer> requestedChildIds = childrenRequest.stream()
                                .map(ScoringCriteriaItemUpdateRequest::getId)
                                .filter(id -> id != null)
                                .collect(Collectors.toSet());

                // ลบ children ที่ไม่อยู่ใน request
                scoringCriteriaParent.getChildren().removeIf(child -> !requestedChildIds.contains(child.getId()));

                // อัปเดตหรือเพิ่ม children
                for (int childIndex = 0; childIndex < childrenRequest.size(); childIndex++) {
                        var scoringCriteriaItemRequest = childrenRequest.get(childIndex);
                        String childOrder = parentOrder + "." + (childIndex + 1);
                        ScoringCriteriaItemJpa scoringCriteriaItem = null;
                        boolean isNew = false;

                        if (scoringCriteriaItemRequest.getId() == null) {
                                // สร้างใหม่
                                scoringCriteriaItem = new ScoringCriteriaItemJpa();
                                isNew = true;
                        } else {
                                // ของเดิม - หาจาก children collection
                                scoringCriteriaItem = scoringCriteriaParent.getChildren().stream()
                                                .filter(child -> child.getId() != null
                                                                && child.getId().equals(
                                                                                scoringCriteriaItemRequest.getId()))
                                                .findFirst()
                                                .orElseThrow(() -> new BaseNotFoundException(
                                                                "error.scoring_criteria_item.notfound",
                                                                scoringCriteriaItemRequest.getId()));
                        }

                        // อัปเดตข้อมูล child
                        updateScoringCriteriaItem(scoringCriteriaItemRequest, scoringCriteriaItem, childOrder);
                        scoringCriteriaItem.setParent(scoringCriteriaParent);
                        scoringCriteriaItem.setVotingAgendaItem(votingAgendaItem);

                        // เพิ่มเข้า collection เฉพาะกรณีที่สร้างใหม่
                        if (isNew) {
                                scoringCriteriaParent.getChildren().add(scoringCriteriaItem);
                        }
                }
        }

        private void updateScoringCriteriaItem(ScoringCriteriaItemUpdateRequest scoringCriteriaItemRequest,
                        ScoringCriteriaItemJpa scoringCriteriaItem, String orderOfCriteria) {
                scoringCriteriaItem.setName(scoringCriteriaItemRequest.getName());
                scoringCriteriaItem.setMaxScore(scoringCriteriaItemRequest.getMaxScore());
                scoringCriteriaItem.setOrderOfCriteria(orderOfCriteria);
        }

        private void addUser(VotingAgendaItemRequest request, VotingAgendaItemJpa votingAgendaItem) {
                request.getMeetingParticipantIds().forEach(userId -> {
                        BDIUserJpa user = userRepo.findById(userId)
                                        .orElseThrow(() -> new BaseNotFoundException("error.user.notfound", userId));
                        VotingAgendaItemUserJpa director = new VotingAgendaItemUserJpa();
                        director.setVotingAgendaItem(votingAgendaItem);
                        director.setUser(user);
                        director.setStatus(CertifyStatus.PENDING_CERTIFICATION);
                        votingAgendaItem.getDirectors().add(director);
                });
        }

        private void updateUser(List<Long> meetingParticipantIds, VotingAgendaItemJpa votingAgendaItem) {
                if (meetingParticipantIds == null) {
                        return;
                }

                // ลบ directors ที่ไม่อยู่ใน request
                votingAgendaItem.getDirectors()
                                .removeIf(director -> !meetingParticipantIds.contains(director.getUser().getId()));

                // อัปเดตหรือเพิ่ม directors
                meetingParticipantIds.forEach(userId -> {
                        // เช็คว่ามี director อยู่แล้วใน collection หรือไม่
                        VotingAgendaItemUserJpa existingDirector = votingAgendaItem.getDirectors().stream()
                                        .filter(director -> director.getUser().getId().equals(userId))
                                        .findFirst()
                                        .orElse(null);

                        if (existingDirector == null) {
                                // สร้างใหม่
                                BDIUserJpa user = userRepo.findById(userId)
                                                .orElseThrow(() -> new BaseNotFoundException("error.user.notfound",
                                                                userId));
                                VotingAgendaItemUserJpa director = new VotingAgendaItemUserJpa();
                                director.setVotingAgendaItem(votingAgendaItem);
                                director.setUser(user);
                                director.setStatus(CertifyStatus.PENDING_CERTIFICATION);
                                votingAgendaItem.getDirectors().add(director);
                        }
                });
        }

        // Return sub-criteria (children only) for a project (order preserved by
        // orderOfCriteria)
        private List<ScoringCriteriaItemJpa> getSubCriteria(Integer projectId) {
                return scoringCriteriaItemRepository.findSubItemsByProject_Id(projectId);
        }

        private List<ScoringCriteriaItemJpa> getParentCriteria(Integer projectId) {
                return scoringCriteriaItemRepository.findParentItemsByProject_Id(projectId);
        }

        // Sum of all scores of a grant application
        private double getGivenTotalScore(Long grantApplicationId) {
                return grantApplicationScoreRepo.findByGrantApplicationId(grantApplicationId).stream()
                                .mapToDouble(GrantApplicationScoreJpa::getScore).sum();
        }

        // Sum of maxScore of all sub-criteria for a project
        private double getMaxTotalScore(Integer projectId) {
                return this.getSubCriteria(projectId).stream()
                                .mapToDouble(ScoringCriteriaItemJpa::getMaxScore).sum();
        }

        // Flat scores for a project: (grantApplicationId, scoringCriteriaId, score)
        // eg.
        // [
        // {grantApplicationId: 1, scoringCriteriaId: 1, score: 10},
        // {grantApplicationId: 1, scoringCriteriaId: 2, score: 20},
        // {grantApplicationId: 2, scoringCriteriaId: 3, score: 30}
        // ]
        private List<FlatScore> getFlatScores(
                        Integer projectId) {
                return grantApplicationScoreRepo.listScoresByProject(projectId);
        }

        private void fillScoresMapWithZero(Map<String, Double> scoresMap, List<ScoringCriteriaItemJpa> criterias) {
                criterias.forEach(i -> scoresMap.put(i.getOrderOfCriteria(), 0.0));
        }

        // eg. {1: "1.1", 2: "1.2", 3: "1.3", 4: "2.1", 5: "2.2"}
        private Map<Integer, String> getCriteriaIdToOrder(List<ScoringCriteriaItemJpa> criterias) {
                return criterias.stream()
                                .collect(Collectors.toMap(ScoringCriteriaItemJpa::getId,
                                                ScoringCriteriaItemJpa::getOrderOfCriteria));
        }

        // eg. {
        // 1: [
        // {grantApplicationId: 1, scoringCriteriaId: 1, score: 10},
        // {grantApplicationId: 1, scoringCriteriaId: 2, score: 20}
        // ],
        // 2: [
        // {grantApplicationId: 2, scoringCriteriaId: 3, score: 30}
        // ]
        // }
        private Map<Long, List<FlatScore>> groupFlatScoreByGrantApplicationId(List<FlatScore> flat) {
                Map<Long, List<FlatScore>> byApp = flat
                                .stream()
                                .collect(Collectors.groupingBy(FlatScore::getGrantApplicationId));
                return byApp;
        }

}
