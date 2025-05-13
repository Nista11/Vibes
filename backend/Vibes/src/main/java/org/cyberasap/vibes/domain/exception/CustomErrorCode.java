package org.cyberasap.vibes.domain.exception;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomErrorCode {
    // 100 - Generic
    DEFAULT_ERROR(100),
    VALIDATION_ERROR(101),

    // 200 - User
    USER_ALREADY_EXISTS(200),
    USER_NOT_FOUND(201),
    USER_ALREADY_VERIFIED(202),
    USER_NOT_VERIFIED(203),

    // 300 - Authority
    AUTHORITY_NOT_FOUND(300),

    // 400 - Mail
    MAIL_SEND_ERROR(400),

    // 500 - Authorization
    AUTH_INVALID_CREDENTIALS(500),

    // 600 - Verification Attempt
    VERIFICATION_ATTEMPT_NOT_FOUND(600),
    VERIFICATION_CODE_EXPIRED(601),
    VERIFICATION_ATTEMPTS_CURRENT_CODE_EXCEEDED(602),
    VERIFICATION_ATTEMPTS_TIME_LIMIT_BETWEEN_NOT_REACHED(603),
    VERIFICATION_CODE_INVALID(604),
    VERIFICATION_NEW_CODE_TIME_LIMIT_BETWEEN_NOT_REACHED(605),
    VERIFICATION_NEW_CODE_LIMIT_EXCEEDED(606),

    // 700 - Location
    LOCATION_ALREADY_EXISTS(600);

    private final int value;
}
