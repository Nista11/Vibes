package org.cyberasap.vibes.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.cyberasap.vibes.domain.entity.Location;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetLocationResponse {
    private String name;

    private String address; // coordinates

    public static GetLocationResponse fromLocation(Location location) {
        return new GetLocationResponse(location.getName(), location.getAddress());
    }
}
