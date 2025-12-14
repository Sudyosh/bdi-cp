package th.or.bdi.fund.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class VotingAgendaItemUserId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "voting_agenda_item_id", nullable = false)
    private Long votingAgendaItemId;

    @Column(name = "user_id", nullable = false)
    private Long userId;
}
