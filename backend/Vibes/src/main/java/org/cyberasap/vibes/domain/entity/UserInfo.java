package org.cyberasap.vibes.domain.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name="user_info")
public class UserInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean isEnabled; // is email verified

    private String refreshToken;

    private Date refreshTokenCreationDate;

    @OneToMany(mappedBy = "userInfo")
    private List<Location> location;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonBackReference
    private VerificationAttempt verificationAttempt;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "event_participation",
            joinColumns = @JoinColumn(name = "user_info_id"),
            inverseJoinColumns = @JoinColumn(name = "event_id"))
    Set<Event> participatedEvents;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_info_authority",
            joinColumns = @JoinColumn(name = "user_info_id", referencedColumnName = "id"),
            foreignKey = @ForeignKey(name="fk_authority_id",
                    foreignKeyDefinition = "FOREIGN KEY (authority_id) REFERENCES authority(id) ON DELETE CASCADE"),
            inverseJoinColumns = @JoinColumn(name = "authority_id", referencedColumnName = "id"),
            inverseForeignKey = @ForeignKey(name="fk_user_info_id",
                    foreignKeyDefinition = "FOREIGN KEY (user_info_id) REFERENCES user_info(id) ON DELETE CASCADE"),
            indexes = {@Index(name = "user_info_id_user_info_authority_index", columnList = "user_info_id")}
    )
    private List<Authority> roles;
}
