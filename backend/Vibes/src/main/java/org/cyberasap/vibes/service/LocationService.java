package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.entity.Location;
import org.cyberasap.vibes.domain.entity.UserInfo;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.request.AddLocationRequest;
import org.cyberasap.vibes.domain.response.GetLocationResponse;
import org.cyberasap.vibes.repository.ILocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationService {
    @Autowired
    private ILocationRepository locationRepository;

    @Autowired
    private UserInfoService userInfoService;

    public void addLocation(AddLocationRequest locationRequest, String userEmail) throws CustomException {
        UserInfo userInfo = userInfoService.loadUserInfoByUsername(userEmail);

        if (locationRepository.existsByName(locationRequest.getName())
                || locationRepository.existsByAddress(locationRequest.getAddress())) {
            throw new CustomException(CustomErrorCode.LOCATION_ALREADY_EXISTS, "Location already exists by name or address");
        }

        Location location = Location.builder()
                .name(locationRequest.getName())
                .address(locationRequest.getAddress())
                .userInfo(userInfo)
                .build();

        locationRepository.save(location);
    }

    public List<GetLocationResponse> getLocationsByUser(String userEmail) {
        return locationRepository.findAllByUserInfo_Email(userEmail).stream()
                .map(l -> new GetLocationResponse(l.getName(), l.getAddress()))
                .collect(Collectors.toList());
    }

    public List<GetLocationResponse> getLocations() {
        return locationRepository.findAll().stream()
                .map(l -> new GetLocationResponse(l.getName(), l.getAddress()))
                .collect(Collectors.toList());
    }
}
