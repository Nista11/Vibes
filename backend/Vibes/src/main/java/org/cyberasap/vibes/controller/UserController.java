package org.cyberasap.vibes.controller;

import jakarta.validation.Valid;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.exception.SimpleCustomException;
import org.cyberasap.vibes.domain.request.LoginRequest;
import org.cyberasap.vibes.domain.request.RegisterRequest;
import org.cyberasap.vibes.domain.request.VerificationRequest;
import org.cyberasap.vibes.domain.response.LoginResponse;
import org.cyberasap.vibes.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserInfoService userInfoService;

    @GetMapping("/get")
    public String get() {
        return "Welcome to User Profile";
    }

    @GetMapping("/admin/get")
    public String adminProfile() {
        return "Welcome to Admin Profile";
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody @Valid RegisterRequest registerRequest) {
        try {
            userInfoService.registerUser(registerRequest);
            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("registerUser", ex);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestBody @Valid VerificationRequest verificationRequest) {
        try {
            userInfoService.verifyUser(verificationRequest);
            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("verifyUser", ex);
        }
    }

    @PostMapping("/new-verification-code")
    public ResponseEntity<?> newVerificationCode(@RequestBody @Valid LoginRequest newVerificationCodeRequest) {
        try {
            userInfoService.newVerificationCodeRequest(newVerificationCodeRequest);
            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("newVerificationCode", ex);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest loginRequest) {
        try {
            LoginResponse response = userInfoService.loginUser(loginRequest, authenticationManager);
            return ResponseEntity.ok().body(response);
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("login", ex);
        }
    }
}
