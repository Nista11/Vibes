package org.cyberasap.vibes.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetLocationResponse {
    private String name;

    private String address; // coordinates
}
