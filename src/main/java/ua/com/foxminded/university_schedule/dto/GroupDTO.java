package ua.com.foxminded.university_schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupDTO {

    private int id;

    @NotBlank(message = "Group name is require")
    @Size(max = 16)
    private String name;

    private FacultyDTO facultyDTO;
    private List<CourseDTO> coursesDTO;
    private List<PersonDTO> personsDTO;
    private List<LessonDTO> lessonsDTO;
}
