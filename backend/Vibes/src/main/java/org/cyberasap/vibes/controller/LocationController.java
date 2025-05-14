package org.cyberasap.vibes.controller;

import jakarta.validation.Valid;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.exception.SimpleCustomException;
import org.cyberasap.vibes.domain.request.AddLocationRequest;
import org.cyberasap.vibes.domain.response.GetLocationResponse;
import org.cyberasap.vibes.jwt.JwtUtil;
import org.cyberasap.vibes.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/location")
public class LocationController {
    @Autowired
    private LocationService locationService;

    @PostMapping("/add")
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

    @GetMapping("/get-all-by-user")
    public ResponseEntity<?> getLocationsByUser(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        try {
            String email = JwtUtil.getEmailFromAuthorizationHeader(authHeader);
            if (email == null) {
                throw new CustomException(CustomErrorCode.AUTH_INVALID_CREDENTIALS, "Bad credentials");
            }

            List<GetLocationResponse> locations = locationService.getLocationsByUser(email);
            return ResponseEntity.ok().body(locations);
        } catch (CustomException ex) {
            return ex.toSimpleCustomExceptionResponse();
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getLocationByUser", ex);
        }
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getLocations() {
        try {
            List<GetLocationResponse> locations = locationService.getLocations();
            return ResponseEntity.ok().body(locations);
        } catch (Exception ex) {
            return SimpleCustomException.handleUnknownException("getLocationByUser", ex);
        }
    }
}
