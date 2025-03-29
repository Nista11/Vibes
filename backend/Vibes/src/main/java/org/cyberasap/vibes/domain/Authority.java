package org.cyberasap.vibes.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name="authority")
public class Authority implements GrantedAuthority {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<UserInfo> users;

    private String role;

    @Builder(builderMethodName = "authorityBuilder1")
    public Authority(String role) {
        this.role = role;
    }

    @Override
    public String getAuthority() {
        return role;
    }

    @Transient
    public static final String ROLE_ADMIN = "ADMIN";
    @Transient
    public static final String ROLE_ADMIN_HAS_AUTHORITY = "hasAuthority('" + ROLE_ADMIN + "')";

    @Transient
    public static final String ROLE_MODERATOR = "MODERATOR";
    @Transient
    public static final String ROLE_MODERATOR_HAS_AUTHORITY = "hasAuthority('" + ROLE_MODERATOR + "')";

    @Transient
    public static final String ROLE_EVENT_CREATOR = "MODERATOR";
    @Transient
    public static final String ROLE_EVENT_CREATOR_HAS_AUTHORITY = "hasAuthority('" + ROLE_EVENT_CREATOR + "')";

    @Transient
    public static final String ROLE_USER = "USER";
    @Transient
    public static final String ROLE_USER_HAS_AUTHORITY = "hasAuthority('" + ROLE_USER + "')";
}
