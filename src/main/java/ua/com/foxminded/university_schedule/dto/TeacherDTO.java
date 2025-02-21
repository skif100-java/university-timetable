package ua.com.foxminded.university_schedule.dto;

import lombok.Data;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Lesson;

import java.util.List;

@Data
public class TeacherDTO extends PersonDTO{

    private String degree;
    private List<Course> courses;
    private List<Lesson> lessons;
}
