package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.CourseDTOConverter;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.repository.CourseRepository;
import ua.com.foxminded.university_schedule.service.CourseService;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final CourseDTOConverter courseDTOConverter;

    public CourseServiceImpl(CourseRepository courseRepository, CourseDTOConverter courseDTOConverter) {
        this.courseRepository = courseRepository;
        this.courseDTOConverter = courseDTOConverter;
    }

    private List<Course> findAll() {
        List<Course> courses = courseRepository.findAll();
        LOGGER.info("Retrieved all courses. Total count: {}", courses.size());
        return courses;
    }

    @Override
    public List<Course> getAllCourses() {
        return findAll();
    }

    @Override
    public List<CourseDTO> getAllAsDTO() {
        return courseDTOConverter.convertCoursesToDTO(findAll());
    }
}
