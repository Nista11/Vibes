package org.cyberasap.vibes.domain;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

public class UserInfoDetails implements UserDetails {

    private String username; // Actually the email
    private String password;
    private List<GrantedAuthority> authorities;
    @Getter
    private String refreshToken;
    @Getter
    private Date refreshTokenCreationDate;
    private boolean isEnabled; // is email verified

    public UserInfoDetails(UserInfo userInfo) {
        this.username = userInfo.getEmail(); // Use email as username
        this.password = userInfo.getPassword();
        this.authorities = new ArrayList<>(userInfo.getRoles());
        this.refreshToken = userInfo.getRefreshToken();
        this.refreshTokenCreationDate = userInfo.getRefreshTokenCreationDate();
        this.isEnabled = userInfo.isEnabled();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return isEnabled;
    }
}

