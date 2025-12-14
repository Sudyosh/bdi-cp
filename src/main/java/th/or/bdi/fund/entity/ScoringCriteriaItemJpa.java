package th.or.bdi.fund.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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

@Entity
@Table(name = "fund_scoring_criteria_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScoringCriteriaItemJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private Double maxScore;

    @Column(name = "order_of_criteria", length = 10, nullable = true)
    private String orderOfCriteria;

    @OneToMany(mappedBy = "scoringCriteriaItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GrantApplicationScoreJpa> grantApplicationScores = new HashSet<>();

    // Parent (Self reference)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ScoringCriteriaItemJpa parent;

    // Children (Reverse reference)
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ScoringCriteriaItemJpa> children = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voting_agenda_item_id", nullable = false)
    private VotingAgendaItemJpa votingAgendaItem;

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

    public void countMaxScore() {
        maxScore = children.stream().map(ScoringCriteriaItemJpa::getMaxScore).reduce(0.0, Double::sum);

    }
}
