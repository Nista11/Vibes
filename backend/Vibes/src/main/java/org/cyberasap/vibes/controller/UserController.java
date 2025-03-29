package org.cyberasap.vibes.controller;

import jakarta.validation.Valid;
import org.cyberasap.vibes.domain.*;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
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
    public ResponseEntity<?> registerUser(@RequestBody @Valid RegisterRequest registerRequest) throws Exception {
        boolean result = userInfoService.registerUser(registerRequest);
        if (!result) {
            return ResponseEntity.badRequest().body(new CustomException("Email is already used!"));
        } else {
            return ResponseEntity.ok().build();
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
    public LoginResponse authenticateAndGetToken(@RequestBody @Valid LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        if (authentication.isAuthenticated()) {
            String refreshToken = userInfoService.generateNewRefreshToken(loginRequest.getEmail());
            String accessToken = jwtUtil.generateToken(loginRequest.getEmail());
            List<String> roles = userInfoService.getRoles(loginRequest.getEmail()).stream()
                    .map(Authority::getAuthority)
                    .toList();

            return new LoginResponse(accessToken, refreshToken, roles);
        } else {
            throw new UsernameNotFoundException("Invalid user request!");
        }
    }
}
