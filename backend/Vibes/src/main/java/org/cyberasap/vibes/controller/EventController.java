package org.cyberasap.vibes.controller;

import jakarta.validation.Valid;
import org.cyberasap.vibes.domain.request.AddEventRequest;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.exception.SimpleCustomException;
import org.cyberasap.vibes.domain.request.AddLocationRequest;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.service.EventService;
import org.cyberasap.vibes.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/event")
public class EventController {
    @Autowired
    private EventService eventService;

    @Autowired
    private LocationService locationService;

    @PostMapping("/add")
    public ResponseEntity<?> addEvent(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                                      @RequestBody @Valid AddEventRequest addEventRequest) {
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
            return SimpleCustomException.handleUnknownException("addEvent", ex);
        }
    }

    @PostMapping("/add-location")
    public ResponseEntity<?> addLocation(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                                         @RequestBody @Valid AddLocationRequest addLocationRequest) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            if (email == null) {
                throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Bad credentials");
            }

            locationService.addLocation(addLocationRequest, email);
            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("addLocation", ex);
        }
    }
}
