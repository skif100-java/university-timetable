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

import java.util.Optional;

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
        checkIfExists(courseDTO);
        LOGGER.debug("Saved course {}", courseDTO.getName());
        courseRepository.save(courseDTOConverter.convert(courseDTO));
    }

    @Override
    public Optional<CourseDTO> findByIdAsDTO(int id) {
        findByIdOrThrow(id);
        LOGGER.info("Retrieved course with ID: {}", id);
        Optional<Course> course = courseRepository.findById(id);
        return course.map(courseDTOConverter::convert);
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

    private void findByIdOrThrow(int id) {
        courseRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    private void checkIfExists(CourseDTO courseDTO) {
        if (courseRepository.findByName(courseDTO.getName()).isPresent()) {
            throw  new EntityAlreadyExistsException("Course", courseDTO.getName());
        }
    }
}
