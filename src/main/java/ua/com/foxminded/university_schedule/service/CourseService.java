package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.model.Course;

import java.util.List;

@Service
public interface CourseService {

    public List<Course> getAllCourses();

    public List<CourseDTO> getAllAsDTO();
}
