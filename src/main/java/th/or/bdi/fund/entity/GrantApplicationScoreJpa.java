package th.or.bdi.fund.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "fund_grant_application_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GrantApplicationScoreJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "grant_application_id", nullable = false)
    private GrantApplicationJpa grantApplication;

    @ManyToOne
    @JoinColumn(name = "scoring_criteria_item_id", nullable = false)
    private ScoringCriteriaItemJpa scoringCriteriaItem;

    @ManyToOne
    @JoinColumn(name = "voting_agenda_item_id", nullable = false)
    private VotingAgendaItemJpa votingAgendaItem;

    private Double score;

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
}
