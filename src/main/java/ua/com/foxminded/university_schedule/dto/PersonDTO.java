package ua.com.foxminded.university_schedule.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Data
@SuperBuilder
public class PersonDTO {

    private String firstName;
    private String lastName;
    private String email;
}
