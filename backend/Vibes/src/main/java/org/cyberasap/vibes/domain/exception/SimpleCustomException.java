package org.cyberasap.vibes.domain.exception;

import lombok.Getter;
import org.springframework.http.ResponseEntity;

@Getter
public class SimpleCustomException {
    private final int code;
    private final String message;

    public SimpleCustomException(CustomErrorCode code, String message) {
        this.code = code.getValue();
        this.message = message;
    }

    public static ResponseEntity<SimpleCustomException> handleUnknownException(String context, Exception e) {
        System.out.println(context + " error: " + e.getMessage());
        SimpleCustomException exception = new SimpleCustomException(CustomErrorCode.DEFAULT_ERROR, "An error occurred");

        return ResponseEntity.badRequest().body(exception);
    }
}
