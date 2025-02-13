package ua.com.foxminded.university_schedule.dto;

import lombok.Getter;
import lombok.Setter;
import ua.com.foxminded.university_schedule.model.Group;

@Getter
@Setter
public class StudentDTO extends PersonDTO{

    private Group group;
}
