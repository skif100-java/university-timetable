package ua.com.foxminded.university_schedule.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TeacherDTO extends PersonDTO{

    private String degree;
    private List<CourseDTO> coursesDTO;
    private List<LessonDTO> lessonsDTO;
}
