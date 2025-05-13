package org.cyberasap.vibes.domain.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddLocationRequest {
    @NotBlank
    @Length(min = 3, max = 255)
    private String name;

    @NotBlank
    @Length(min = 1, max = 255)
    private String address; // coordinates
}
