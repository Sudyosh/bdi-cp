package th.or.bdi.fund.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import th.or.bdi.fund.domain.valueobject.CertifyStatus;

@Entity
@Table(name = "fund_voting_agenda_item_map_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VotingAgendaItemUserJpa {
    @EmbeddedId
    private VotingAgendaItemUserId id;

    @MapsId("votingAgendaItemId")
    @ManyToOne
    @JoinColumn(name = "voting_agenda_item_id", nullable = false)
    private VotingAgendaItemJpa votingAgendaItem;

    @MapsId("userId")
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private BDIUserJpa user;

    // Override setter เพื่อสร้าง id object ก่อนที่ Hibernate จะพยายาม set field
    public void setVotingAgendaItem(VotingAgendaItemJpa votingAgendaItem) {
        this.votingAgendaItem = votingAgendaItem;
        // สร้าง id object ถ้ายังไม่มี เพื่อให้ Hibernate สามารถ set field ได้
        if (id == null) {
            id = new VotingAgendaItemUserId();
        }
    }

    public void setUser(BDIUserJpa user) {
        this.user = user;
        // สร้าง id object ถ้ายังไม่มี เพื่อให้ Hibernate สามารถ set field ได้
        if (id == null) {
            id = new VotingAgendaItemUserId();
        }
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50, nullable = false)
    private CertifyStatus status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        // @MapsId จะจัดการ id อัตโนมัติจาก relationships เมื่อ entity ถูก persist
        // ไม่ต้องสร้าง id เอง เพราะ JPA จะ map id จาก votingAgendaItem และ user
        // อัตโนมัติ
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) {
            status = CertifyStatus.PENDING_CERTIFICATION;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
