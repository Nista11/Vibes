package org.cyberasap.vibes.domain.exception;

import org.springframework.http.ResponseEntity;

public class CustomException extends Exception {
    private final CustomErrorCode code;
    private final String message;

    public CustomException(CustomErrorCode code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ResponseEntity<SimpleCustomException> toSimpleCustomExceptionResponse() {
        return ResponseEntity.badRequest().body(new SimpleCustomException(code, message));
    }
}
