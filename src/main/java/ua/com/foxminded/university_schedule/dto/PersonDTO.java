package ua.com.foxminded.university_schedule.dto;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;
import jakarta.validation.constraints.NotBlank;

@NoArgsConstructor
@AllArgsConstructor
@Data
@SuperBuilder
public class PersonDTO {

    private Integer id;

    @NotBlank(message = "First name is require")
    @Size(max = 255)
    private String firstName;

    @NotBlank(message = "Last name is require")
    @Size(max = 255)
    private String lastName;

    @NotBlank(message = "Email is require")
    @Size(max = 255)
    private String email;

}
