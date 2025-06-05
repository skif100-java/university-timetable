package ua.com.foxminded.university_schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CourseDTO {

    private int id;

    @NotBlank(message = "Course name is require")
    @Size(max = 255)
    private String name;

    @NotBlank(message = "Description is require")
    @Size(max = 255)
    private String description;

    private List<TeacherDTO> teachersDTO;
    private List<GroupDTO> groupsDTO;
}
