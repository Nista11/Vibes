package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.Authority;
import org.cyberasap.vibes.domain.RegisterRequest;
import org.cyberasap.vibes.domain.UserInfo;
import org.cyberasap.vibes.domain.UserInfoDetails;
import org.cyberasap.vibes.repository.IAuthorityRepository;
import org.cyberasap.vibes.repository.IUserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UserInfoService implements UserDetailsService {

    @Autowired
    private IUserInfoRepository repository;

    @Autowired
    private IAuthorityRepository authorityRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserInfo> userDetail = repository.findByEmail(username); // Assuming 'email' is used as username

        return userDetail.map(UserInfoDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public List<Authority> getRoles(String username) {
        Optional<UserInfo> userInfo = repository.findByEmail(username);

        return userInfo
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username))
                .getRoles();
    }

    public boolean registerUser(RegisterRequest registerRequest) throws Exception {
        Optional<UserInfo> alreadyFoundUserInfo = repository.findByEmail(registerRequest.getEmail());

        if (alreadyFoundUserInfo.isPresent()) {
            return false;
        }

        Authority userAuthority = authorityRepository.findAuthorityByRole(Authority.ROLE_USER)
                .orElseThrow(() -> new Exception("Authority not found"));

        // TODO: add isEnabled field and RegisterCode field for sending code to email to check authenticity
        UserInfo userInfo = UserInfo.builder()
                .name(registerRequest.getName())
                .email(registerRequest.getEmail())
                .password(encoder.encode(registerRequest.getPassword()))
                .roles(List.of(userAuthority))
                .build();

        repository.save(userInfo);

        return true;
    }

    public String generateNewRefreshToken(String email) throws UsernameNotFoundException  {
        Optional<UserInfo> userInfoOptional = repository.findByEmail(email);

        if (userInfoOptional.isEmpty()) {
            throw new UsernameNotFoundException("User not found: " + email);
        }

        SecureRandom secureRandom = new SecureRandom();
        byte[] tokenBytes = new byte[64]; // 64 bytes = 512 bits
        secureRandom.nextBytes(tokenBytes);
        String newRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        UserInfo userInfo = userInfoOptional.get();
        userInfo.setRefreshToken(newRefreshToken);
        userInfo.setRefreshTokenCreationDate(new Date(System.currentTimeMillis()));
        repository.save(userInfo);

        return newRefreshToken;
    }
}
