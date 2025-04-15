package ua.com.foxminded.university_schedule.dto;

import lombok.*;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupDTO {

    private int id;
    private  String name;
    private List<CourseDTO> coursesDTO;
    private List<PersonDTO> personsDTO;
}
