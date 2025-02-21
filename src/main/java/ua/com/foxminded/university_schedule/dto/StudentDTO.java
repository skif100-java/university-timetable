package ua.com.foxminded.university_schedule.dto;

import lombok.Data;
import ua.com.foxminded.university_schedule.model.Group;

@Data
public class StudentDTO extends PersonDTO{

    private Group group;
}
