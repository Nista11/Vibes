package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.entity.Authority;
import org.cyberasap.vibes.domain.entity.UserInfo;
import org.cyberasap.vibes.domain.entity.UserInfoDetails;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.request.LoginRequest;
import org.cyberasap.vibes.domain.request.RegisterRequest;
import org.cyberasap.vibes.domain.request.VerificationRequest;
import org.cyberasap.vibes.domain.response.LoginResponse;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.repository.IAuthorityRepository;
import org.cyberasap.vibes.repository.IUserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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
    private JwtUtil jwtUtil;

    @Autowired
    private VerificationAttemptService verificationAttemptService;

    @Autowired
    private IUserInfoRepository userInfoRepository;

    @Autowired
    private IAuthorityRepository authorityRepository;

    @Autowired
    private PasswordEncoder encoder;

    public void registerUser(RegisterRequest registerRequest) throws CustomException {
        if (userInfoRepository.existsByEmail(registerRequest.getEmail())) {
            throw new CustomException(CustomErrorCode.USER_ALREADY_EXISTS, "Email already used");
        }

        Authority userAuthority = authorityRepository.findAuthorityByRole(Authority.Role.USER.toString())
                .orElseThrow(() -> new CustomException(CustomErrorCode.AUTHORITY_NOT_FOUND, "User role does not exist"));

        UserInfo userInfo = UserInfo.builder()
                .name(registerRequest.getName())
                .email(registerRequest.getEmail())
                .password(encoder.encode(registerRequest.getPassword()))
                .roles(List.of(userAuthority))
                .isEnabled(false)
                .build();

        UserInfo savedUser = userInfoRepository.save(userInfo);
        verificationAttemptService.createVerificationAttempt(savedUser);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserInfo> userDetail = userInfoRepository.findByEmail(username); // Assuming 'email' is used as username

        return userDetail.map(UserInfoDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public UserInfo loadUserInfoByUsername(String username) throws CustomException {
        Optional<UserInfo> userInfo = userInfoRepository.findByEmail(username); // Assuming 'email' is used as username

        return userInfo
                .orElseThrow(() -> new CustomException(CustomErrorCode.USER_NOT_FOUND, "User not found"));
    }

    public String generateNewRefreshToken(String email) throws UsernameNotFoundException  {
        Optional<UserInfo> userInfoOptional = userInfoRepository.findByEmail(email);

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
        userInfoRepository.save(userInfo);

        return newRefreshToken;
    }

    public void verifyUser(VerificationRequest verificationRequest) throws CustomException {
        UserInfo user = loadUserInfoByUsername(verificationRequest.getEmail());
        checkUserAuthenticatedAndNotVerified(user, verificationRequest.getPassword());
        verificationAttemptService.verify(verificationRequest.getEmail(), verificationRequest.getVerificationCode());
        user.setEnabled(true);
        userInfoRepository.save(user);
    }

    public void newVerificationCodeRequest(LoginRequest newVerificationCodeRequest) throws CustomException {
        UserInfo user = loadUserInfoByUsername(newVerificationCodeRequest.getEmail());
        checkUserAuthenticatedAndNotVerified(user, newVerificationCodeRequest.getPassword());

        verificationAttemptService.newVerificationCode(newVerificationCodeRequest.getEmail());
    }

    public LoginResponse loginUser(LoginRequest loginRequest, AuthenticationManager authenticationManager) throws CustomException {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            if (authentication.isAuthenticated()) {
                String refreshToken = generateNewRefreshToken(loginRequest.getEmail());
                String accessToken = jwtUtil.generateAccessToken(loginRequest.getEmail());
                List<String> roles = getRoles(loginRequest.getEmail()).stream()
                        .map(Authority::getAuthority)
                        .toList();

                return new LoginResponse(accessToken, refreshToken, roles);
            } else {
                throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Invalid credentials");
            }
        } catch (DisabledException e) {
            throw new CustomException(CustomErrorCode.USER_NOT_VERIFIED, "Email is not verified");
        } catch (BadCredentialsException e) {
            throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Invalid credentials");
        }
    }

    private List<Authority> getRoles(String username) throws CustomException {
        Optional<UserInfo> userInfo = userInfoRepository.findByEmail(username);

        return userInfo
                .orElseThrow(() -> new CustomException(CustomErrorCode.USER_NOT_FOUND, "User not found"))
                .getRoles();
    }

    private void checkUserAuthenticatedAndNotVerified(UserInfo user, String password) throws CustomException {
        if (!encoder.matches(password, user.getPassword())) {
            throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Invalid credentials");
        }

        if (user.isEnabled()) {
            throw new CustomException(CustomErrorCode.USER_ALREADY_VERIFIED, "User is already verified");
        }
    }
}
