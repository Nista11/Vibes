package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.entity.Event;
import org.cyberasap.vibes.domain.entity.Location;
import org.cyberasap.vibes.domain.entity.UserInfo;
import org.cyberasap.vibes.domain.exception.CustomErrorCode;
import org.cyberasap.vibes.domain.exception.CustomException;
import org.cyberasap.vibes.domain.request.AddEventRequest;
import org.cyberasap.vibes.domain.response.GetEventDetailedResponse;
import org.cyberasap.vibes.domain.response.GetEventResponse;
import org.cyberasap.vibes.repository.IEventRepository;
import org.cyberasap.vibes.repository.ILocationRepository;
import org.cyberasap.vibes.repository.IUserInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {
    @Autowired
    private IEventRepository eventRepository;

    @Autowired
    ILocationRepository locationRepository;

    @Autowired
    UserInfoService userInfoService;

    @Autowired
    IUserInfoRepository userInfoRepository;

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
                .description(addEventRequest.getDescription())
                .location(location)
                .duration(addEventRequest.getDuration())
                .date(addEventRequest.getDate())
                .seats(addEventRequest.getSeats())
                .build();

        eventRepository.save(event);
    }

    public GetEventDetailedResponse getEventByIdAuth(Long eventId, String email) throws CustomException {
        UserInfo user = userInfoService.loadUserInfoByUsername(email);
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException(CustomErrorCode.EVENT_NOT_FOUND, "Event with given id not found"));

        boolean userParticipates = user.getParticipatedEvents().stream()
                .anyMatch(e -> e.getId().equals(eventId));

        return GetEventDetailedResponse.fromEvent(event, userParticipates);
    }

    public List<GetEventResponse> getEventsByUserCreated(String userEmail) {
        return eventRepository.findAllByLocation_UserInfo_Email(userEmail).stream()
                .map(GetEventResponse::fromEvent)
                .toList();
    }

    public List<GetEventResponse> getEventsByUserParticipates(String userEmail) throws CustomException {
        UserInfo user = userInfoService.loadUserInfoByUsername(userEmail);
        return user.getParticipatedEvents().stream()
                .map(GetEventResponse::fromEvent)
                .toList();
    }

    public List<GetEventResponse> getEventsByLocation(String locationName) {
        return eventRepository.findAllByLocation_Name(locationName).stream()
                .map(GetEventResponse::fromEvent)
                .toList();
    }

    public List<GetEventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(GetEventResponse::fromEvent)
                .toList();
    }

    public void participateAtEvent(Long eventId, String userEmail) throws CustomException {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException(CustomErrorCode.EVENT_NOT_FOUND, "Event with given id not found"));

        UserInfo user = userInfoService.loadUserInfoByUsername(userEmail);

        if (event.getParticipants().size() >= event.getSeats()) {
            throw new CustomException(CustomErrorCode.EVENT_IS_AT_MAX_CAPACITY, "Event is at max capacity");
        }

        if (event.getParticipants()
                .stream().anyMatch(participant -> participant.getEmail().equals(user.getEmail()))) {
            throw new CustomException(CustomErrorCode.EVENT_ALREADY_HAS_USER_AS_PARTICIPANT,
                    "User is already participating at this event");
        }

        Event eventToAdd = Event.builder()
                .id(event.getId())
                .build();

        user.getParticipatedEvents().add(eventToAdd);
        userInfoRepository.save(user);
    }
}
