package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.*;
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
    private VerificationAttemptService verificationAttemptService;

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

    public UserInfo loadUserInfoByUsername(String username) throws UsernameNotFoundException {
        Optional<UserInfo> userInfo = repository.findByEmail(username); // Assuming 'email' is used as username

        return userInfo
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

        UserInfo userInfo = UserInfo.builder()
                .name(registerRequest.getName())
                .email(registerRequest.getEmail())
                .password(encoder.encode(registerRequest.getPassword()))
                .roles(List.of(userAuthority))
                .isEnabled(false)
                .build();

        UserInfo savedUser = repository.save(userInfo);
        verificationAttemptService.createVerificationAttempt(savedUser);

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

    public void verifyUser(VerificationRequest verificationRequest) throws Exception {
        try {
            UserInfo user = loadUserInfoByUsername(verificationRequest.getEmail());
            if (!encoder.matches(verificationRequest.getPassword(), user.getPassword())) {
                throw new Exception("Invalid credentials");
            }

            if (user.isEnabled()) {
                throw new Exception("User is already verified");
            }

            verificationAttemptService.verify(verificationRequest.getEmail(), verificationRequest.getVerificationCode());

            user.setEnabled(true);
            repository.save(user);
        } catch (UsernameNotFoundException e) {
            throw new Exception("Invalid credentials");
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public void newVerificationCodeRequest(LoginRequest newVerificationCodeRequest) throws Exception {
        try {
            UserDetails user = loadUserByUsername(newVerificationCodeRequest.getEmail());
            if (!encoder.matches(newVerificationCodeRequest.getPassword(), user.getPassword())) {
                throw new Exception("Invalid credentials");
            }

            if (user.isEnabled()) {
                throw new Exception("User is already verified");
            }

            verificationAttemptService.newVerificationCode(newVerificationCodeRequest.getEmail());
        } catch (UsernameNotFoundException e) {
            throw new Exception("Invalid credentials");
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
