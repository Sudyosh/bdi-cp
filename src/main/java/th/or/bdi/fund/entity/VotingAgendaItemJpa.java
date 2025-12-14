package th.or.bdi.fund.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.CertifyStatus;
import th.or.bdi.fund.domain.valueobject.ProjectStatus.VotingAgendaStatus;

@Entity
@Table(name = "fund_voting_agenda_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VotingAgendaItemJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectJpa project;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private VotingAgendaStatus status;

    private LocalDateTime meetingStartAt;
    private LocalDateTime meetingEndAt;

    @Column(name = "link_score_summary", length = 255, nullable = true)
    private String linkScoreSummary;

    @Column(name = "meeting_resolution", length = 2000, nullable = true)
    private String meetingResolution;

    private LocalDateTime certificationDueDate;
    private LocalDateTime certificationAt;

    @Column(name = "is_final_score", nullable = false)
    private boolean isFinalScore = false;

    // ผู้เข้าร่วมประชุม
    @OneToMany(mappedBy = "votingAgendaItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<VotingAgendaItemUserJpa> directors = new HashSet<>();

    @OneToMany(mappedBy = "votingAgendaItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GrantApplicationScoreJpa> grantApplicationScores = new HashSet<>();

    @OneToMany(mappedBy = "votingAgendaItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ScoringCriteriaItemJpa> scoringCriteriaItems = new HashSet<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public VotingAgendaItemJpa(ProjectJpa project, String title, String description, LocalDateTime meetingStartAt,
            LocalDateTime meetingEndAt) {
        this.project = project;
        this.title = title;
        this.description = description;
        this.meetingStartAt = meetingStartAt;
        this.meetingEndAt = meetingEndAt;
    }

    public void changeStatusToWaitingForAppointment() {
        this.status = VotingAgendaStatus.WAITING_FOR_APPOINTMENT;
        this.project.changeVotingAgendaStatus();
        this.certificationDueDate = null;
        this.certificationAt = null;
    }

    public void changeStatusToAppointmentCompleted() {
        this.status = VotingAgendaStatus.APPOINTMENT_COMPLETED;
        this.project.changeVotingAgendaStatus();
        this.certificationDueDate = null;
        this.certificationAt = null;
    }

    public void changeStatusToPendingVoting() {
        this.status = VotingAgendaStatus.PENDING_VOTING;
        this.project.changeVotingAgendaStatus();
        this.certificationDueDate = null;
        this.certificationAt = null;
    }

    public void changeStatusToPendingCertification() {
        this.status = VotingAgendaStatus.PENDING_CERTIFICATION;
        this.project.changeVotingAgendaStatus();
        this.certificationDueDate = LocalDateTime.now().plusDays(7);
        this.certificationAt = null;
    }

    public void changeStatusToCertificationCompleted() {
        this.status = VotingAgendaStatus.CERTIFICATION_COMPLETED;
        this.project.changeVotingAgendaStatus();
        this.project.changeNotificationResultStatusToWaitForEsarabun();
        this.certificationAt = LocalDateTime.now();
    }

    public void changeStatusToNotCertified() {
        this.status = VotingAgendaStatus.NOT_CERTIFIED;
        this.project.changeVotingAgendaStatus();
        this.certificationDueDate = null;
        this.certificationAt = null;
    }

    public void changeStatusToCancelled() {
        this.status = VotingAgendaStatus.CANCELLED;
        this.project.changeVotingAgendaStatus();
        this.certificationDueDate = null;
        this.certificationAt = null;
    }

    public boolean isStatusAppointmentCompleted() {
        return this.status == VotingAgendaStatus.APPOINTMENT_COMPLETED;
    }

    public boolean isStatusPendingVoting() {
        return this.status == VotingAgendaStatus.PENDING_VOTING;
    }

    public boolean isStatusWaitingForMeeting() {
        return this.status == VotingAgendaStatus.WAITING_FOR_MEETING;
    }

    public boolean isStatusPendingCertification() {
        return this.status == VotingAgendaStatus.PENDING_CERTIFICATION;
    }

    public boolean isStatusCertificationCompleted() {
        return this.status == VotingAgendaStatus.CERTIFICATION_COMPLETED;
    }

    public boolean isStatusNotCertified() {
        return this.status == VotingAgendaStatus.NOT_CERTIFIED;
    }

    public boolean isStatusCancelled() {
        return this.status == VotingAgendaStatus.CANCELLED;
    }

    /**
     * ตรวจสอบว่ากรรมการเห็นชอบมากกว่ากึ่งหนึ่งของทั้งหมดหรือไม่
     */
    public boolean isDirectorApprovedMoreThanHalf() {
        if (this.directors.size() == 0) {
            return false;
        }

        long approvedCount = this.directors.stream()
                .filter(director -> director.getStatus() == CertifyStatus.CERTIFICATION_COMPLETED)
                .count();

        return approvedCount > this.directors.size() / 2;
    }

    public boolean isAllDirectorsCertificationCompleted() {
        return this.directors.stream()
                .allMatch(director -> director.getStatus() == CertifyStatus.CERTIFICATION_COMPLETED);
    }

}
