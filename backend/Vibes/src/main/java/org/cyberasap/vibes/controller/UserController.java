package org.cyberasap.vibes.controller;

import jakarta.validation.Valid;
import org.cyberasap.vibes.domain.*;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.service.MailService;
import org.cyberasap.vibes.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody @Valid RegisterRequest registerRequest) {
        try {
            boolean result = userInfoService.registerUser(registerRequest);
            if (!result) {
                return ResponseEntity.badRequest().body(new CustomException("Email is already used!"));
            } else {
                return ResponseEntity.ok().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new CustomException(e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestBody @Valid VerificationRequest verificationRequest) {
        try {
            userInfoService.verifyUser(verificationRequest);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new CustomException(e.getMessage()));
        }
    }

    @PostMapping("/new-verification-code")
    public ResponseEntity<?> newVerificationCode(@RequestBody @Valid LoginRequest newVerificationCodeRequest) {
        try {
            userInfoService.newVerificationCodeRequest(newVerificationCodeRequest);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new CustomException(e.getMessage()));
        }
    }

    @GetMapping("/get")
    @PreAuthorize(Authority.ROLE_USER_HAS_AUTHORITY)
    public String get() {
        return "Welcome to User Profile";
    }

    @GetMapping("/admin/get")
    @PreAuthorize(Authority.ROLE_ADMIN_HAS_AUTHORITY)
    public String adminProfile() {
        return "Welcome to Admin Profile";
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateAndGetToken(@RequestBody @Valid LoginRequest loginRequest) {
        try {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            if (authentication.isAuthenticated()) {
                String refreshToken = userInfoService.generateNewRefreshToken(loginRequest.getEmail());
                String accessToken = jwtUtil.generateToken(loginRequest.getEmail());
                List<String> roles = userInfoService.getRoles(loginRequest.getEmail()).stream()
                        .map(Authority::getAuthority)
                        .toList();

                return ResponseEntity.ok().body(new LoginResponse(accessToken, refreshToken, roles));
            } else {
                throw new UsernameNotFoundException("Invalid credentials");
            }
        } catch (DisabledException e) {
            return ResponseEntity.badRequest().body(new CustomException("Email is not verified"));
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.badRequest().body(new CustomException(e.getMessage()));
        }
    }
}
