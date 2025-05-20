package org.cyberasap.vibes.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.cyberasap.vibes.domain.entity.Event;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetEventResponse {
    private Long id;

    private String imageLink;

    private String name;

    private String description;

    private GetLocationResponse location;

    private Long duration;

    private Date date;

    private Integer seats;

    public static GetEventResponse fromEvent(Event event) {
        return GetEventResponse.builder()
                .id(event.getId())
                .imageLink(event.getImageLink())
                .name(event.getName())
                .description(event.getDescription())
                .location(GetLocationResponse.fromLocation(event.getLocation()))
                .duration(event.getDuration())
                .date(event.getDate())
                .seats(event.getSeats())
                .build();
    }
}
