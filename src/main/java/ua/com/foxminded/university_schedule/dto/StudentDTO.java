package ua.com.foxminded.university_schedule.dto;

import lombok.Data;

@Data
public class StudentDTO extends PersonDTO{

    private GroupDTO groupDTO;
}
