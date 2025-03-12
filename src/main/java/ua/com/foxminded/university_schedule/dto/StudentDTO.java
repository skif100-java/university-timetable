package ua.com.foxminded.university_schedule.dto;

import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
public class StudentDTO extends PersonDTO{

    private GroupDTO groupDTO;
}
