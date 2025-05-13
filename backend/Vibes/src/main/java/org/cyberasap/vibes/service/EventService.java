package org.cyberasap.vibes.service;

import org.cyberasap.vibes.domain.request.AddEventRequest;
import org.cyberasap.vibes.repository.IEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EventService {
    @Autowired
    private IEventRepository eventRepository;

    public void addEvent(AddEventRequest addEventRequest, String userEmail) {
        // retrieve location

    }
}
