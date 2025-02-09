package ua.com.foxminded.university_schedule.service.impl;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.repository.CourseRepository;

import java.util.List;

@Service
public class CourseServiceImpl {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> findAll(){
        return courseRepository.findAll();
    }
}
