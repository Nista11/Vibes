package org.cyberasap.vibes.domain.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
    @NotBlank
    @Length(min = 3, max = 100)
    private String name;

    @NotBlank
    @Length(min = 6, max = 100)
    @Email
    private String email;

    @NotBlank
    @Length(min = 8, max = 255)
    private String password;
}
