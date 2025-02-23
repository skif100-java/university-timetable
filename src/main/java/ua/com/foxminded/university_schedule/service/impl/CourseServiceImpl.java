package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Override
    public Page<CourseDTO> findAllAsDTO(Pageable pageable) {
        Page<Course> coursesPage = courseRepository.findAll(pageable);
        LOGGER.info("Retrieved courses. Page: {}, Size: {}, Total count: {}", coursesPage.getNumber(), coursesPage.getSize(),
                coursesPage.getTotalElements());
        return coursesPage.map(courseDTOConverter::converter);
    }
}
