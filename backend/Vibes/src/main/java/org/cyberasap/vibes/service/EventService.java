package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.entity.Event;
import org.cyberasap.vibes.domain.entity.Location;
import org.cyberasap.vibes.domain.entity.UserInfo;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.request.AddEventRequest;
import org.cyberasap.vibes.repository.IEventRepository;
import org.cyberasap.vibes.repository.ILocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class EventService {
    @Autowired
    private IEventRepository eventRepository;

    @Autowired
    ILocationRepository locationRepository;

    public void addEvent(AddEventRequest addEventRequest, String userEmail) throws CustomException {
        Location location = locationRepository.findByName(addEventRequest.getLocationName())
                .orElseThrow(() -> new CustomException(CustomErrorCode.LOCATION_NOT_FOUND, "Location not found"));

        if (!userEmail.equals(location.getUserInfo().getEmail())) {
            throw new CustomException(CustomErrorCode.LOCATION_DOES_NOT_BELONG_TO_USER, "Location does not belong to user");
        }

        if (addEventRequest.getDate().before(new Date(System.currentTimeMillis()))) {
            throw new CustomException(CustomErrorCode.EVENT_DATE_IS_IN_THE_PAST, "Event date is in the past");
        }

        Event event = Event.builder()
                .imageLink(addEventRequest.getImageLink())
                .name(addEventRequest.getName())
                .location(location)
                .duration(addEventRequest.getDuration())
                .date(addEventRequest.getDate())
                .seats(addEventRequest.getSeats())
                .build();

        eventRepository.save(event);
    }
}
