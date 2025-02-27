package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.CourseDTOConverter;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.repository.CourseRepository;
import ua.com.foxminded.university_schedule.service.CourseService;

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
    @Transactional
    public void save(CourseDTO courseDTO) {
        Course course = courseDTOConverter.convert(courseDTO);
        checkIfExists(course);
        courseRepository.save(course);
        LOGGER.debug("Saved course {}", courseDTO.getName());
    }

    @Override
    public CourseDTO findByIdAsDTO(int id) {
        Course course = findByIdOrThrow(id);
        LOGGER.info("Retrieved course with ID: {}", id);
        return courseDTOConverter.convert(course);
    }

    @Override
    public Page<CourseDTO> findAllAsDTO(Pageable pageable) {
        Page<Course> coursesPage = courseRepository.findAll(pageable);
        LOGGER.info("Retrieved courses. Page: {}, Size: {}, Total count: {}", coursesPage.getNumber(), coursesPage.getSize(),
                coursesPage.getTotalElements());
        return coursesPage.map(courseDTOConverter::convert);
    }

    @Transactional
    @Override
    public void deleteById(int id) {
        findByIdOrThrow(id);
        courseRepository.deleteById(id);
        LOGGER.info("Deleted course with ID: {}", id);
    }

    private Course findByIdOrThrow(int id) {
        return courseRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    @Override
    public void checkIfExists(Course course) {
        if (courseRepository.findByName(course.getName()).isPresent()) {
            throw  new EntityAlreadyExistsException("Course", course.getName());
        }
    }
}
