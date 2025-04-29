package org.cyberasap.vibes.controller;

import org.cyberasap.vibes.domain.AddEventRequest;
import org.cyberasap.vibes.domain.CustomErrorCode;
import org.cyberasap.vibes.domain.CustomException;
import org.cyberasap.vibes.domain.SimpleCustomException;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/event")
public class EventController {
    @Autowired
    private EventService eventService;

    @PostMapping("/add")
    public ResponseEntity<?> addEvent(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                                      @RequestBody AddEventRequest addEventRequest) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            if (email == null) {
                throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Bad credentials");
            }

            eventService.addEvent(addEventRequest, email);
            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("registerUser", ex);
        }
    }

    // add location
}
