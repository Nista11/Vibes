package org.cyberasap.vibes.controller;

import jakarta.validation.Valid;
import org.cyberasap.vibes.domain.request.AddEventRequest;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.exception.SimpleCustomException;
import org.cyberasap.vibes.domain.response.GetEventDetailedResponse;
import org.cyberasap.vibes.domain.response.GetEventResponse;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/event")
public class EventController {
    @Autowired
    private EventService eventService;

    @PostMapping("/add")
    public ResponseEntity<?> addEvent(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                                      @RequestBody @Valid AddEventRequest addEventRequest) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            eventService.addEvent(addEventRequest, email);
            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("addEvent", ex);
        }
    }

    @GetMapping("/get-all-by-user-created")
    public ResponseEntity<?> getEventsByUserCreated(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            List<GetEventResponse> events = eventService.getEventsByUserCreated(email);
            return ResponseEntity.ok().body(events);
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getEventsByUserCreated", ex);
        }
    }

    @GetMapping("/get-all-by-user-participates")
    public ResponseEntity<?> getEventsByUserParticipates(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            List<GetEventResponse> events = eventService.getEventsByUserParticipates(email);
            return ResponseEntity.ok().body(events);
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getEventsByUserParticipates", ex);
        }
    }

    @GetMapping("/get-all-by-location/{locationName}")
    public ResponseEntity<?> getEventsByLocation(@PathVariable String locationName) {
        try {
            List<GetEventResponse> events = eventService.getEventsByLocation(locationName);
            return ResponseEntity.ok().body(events);
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getEventsByLocation", ex);
        }
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getEvents() {
        try {
            List<GetEventResponse> events = eventService.getAllEvents();
            return ResponseEntity.ok().body(events);
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getEvents", ex);
        }
    }

    @GetMapping("/get-by-id-auth/{eventId}")
    public ResponseEntity<?> getByIdAuth(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                                                @PathVariable Long eventId) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            GetEventDetailedResponse eventResponse = eventService.getEventByIdAuth(eventId, email);

            return ResponseEntity.ok().body(eventResponse);
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getByIdAuth", ex);
        }
    }

    @PostMapping("/participate/{eventId}")
    public ResponseEntity<?> participateAtEvent(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                                                @PathVariable Long eventId) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            eventService.participateAtEvent(eventId, email);

            return ResponseEntity.ok().build();
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("participateAtEvent", ex);
        }
    }
}
