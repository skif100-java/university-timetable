package ua.com.foxminded.university_schedule.dto;

import lombok.Data;

import java.util.List;

@Data
public class GroupDTO {

    private int id;
    private  String name;
    private List<CourseDTO> coursesDTO;
    private List<PersonDTO> personsDTO;
}
