package org.cyberasap.vibes.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddEventRequest {
    @NotBlank
    @Length(min = 2, max = 2000)
    private String imageLink;

    @NotBlank
    @Length(min = 3, max = 255)
    private String name;

    @NotBlank
    @Length(min = 3, max = 4000)
    private String description;

    @NotBlank
    private String locationName;

    @NotNull
    @Positive
    private Long duration;

    @NotNull
    private Date date;

    @NotNull
    @Positive
    private Integer seats;
}
