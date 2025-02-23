package ua.com.foxminded.university_schedule.dto;

import lombok.Data;

import java.util.List;

@Data
public class TeacherDTO extends PersonDTO{

    private String degree;
    private List<CourseDTO> coursesDTO;
    private List<LessonDTO> lessonsDTO;
}
