package ua.com.foxminded.university_schedule.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PersonDTO {

    private String firstName;
    private String lastName;
    private String email;

}
