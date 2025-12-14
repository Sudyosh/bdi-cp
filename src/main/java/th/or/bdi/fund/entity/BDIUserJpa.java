package th.or.bdi.fund.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bdi_users", indexes = {
        @Index(name = "user_login_key", columnList = "user_login"),
        @Index(name = "user_nicename", columnList = "user_nicename"),
        @Index(name = "user_email_key", columnList = "user_email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BDIUserJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false, updatable = false)
    private Long id;

    @Column(name = "user_login", length = 60, nullable = false)
    private String userLogin;

    @Column(name = "user_pass", length = 255, nullable = false)
    private String userPass;

    @Column(name = "user_nicename", length = 50, nullable = false)
    private String userNicename;

    @Column(name = "user_email", length = 100, nullable = false)
    private String userEmail;

    @Column(name = "user_url", length = 100, nullable = false)
    private String userUrl;

    @Column(name = "user_registered", nullable = false)
    private LocalDateTime userRegistered;

    @Column(name = "user_activation_key", length = 255, nullable = false)
    private String userActivationKey;

    @Column(name = "user_status", nullable = false)
    private Integer userStatus;

    @Column(name = "display_name", length = 250, nullable = false)
    private String displayName;

    private BDIUserJpa(Long id) {
        this.id = id;
    }

    public static BDIUserJpa referenceOf(Long id) {
        return new BDIUserJpa(id);
    }
}
