package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.CourseDTOConverter;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.exeption.CourseExistsException;
import ua.com.foxminded.university_schedule.exeption.DuplicateGroupInCourseException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.DuplicateTeacherInCourseException;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.CourseRepository;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.CourseService;

@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final GroupRepository groupRepository;
    private final CourseDTOConverter courseDTOConverter;

    public CourseServiceImpl(CourseRepository courseRepository, TeacherRepository teacherRepository, GroupRepository groupRepository, CourseDTOConverter courseDTOConverter) {
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.groupRepository = groupRepository;
        this.courseDTOConverter = courseDTOConverter;
    }

    @Override
    @Transactional
    public void save(CourseDTO courseDTO) {
        Course course = courseDTOConverter.toCourse(courseDTO);
        checkIfExists(course);
        courseRepository.save(course);
        LOGGER.debug("Saved course {}", courseDTO.getName());
    }

    @Transactional
    @Override
    public void saveNewCourse(CourseDTO courseDTO) {
        Course course = new Course();
        course.setName(courseDTO.getName());
        course.setDescription(courseDTO.getDescription());
        checkIfExists(course);
        courseRepository.save(course);
        LOGGER.debug("Saved new course {}", courseDTO.getName());
    }

    @Transactional
    @Override
    public void update(CourseDTO courseDTO) {
        Course course = courseDTOConverter.toCourse(courseDTO);
        courseRepository.save(course);
        LOGGER.debug("Updated course {}", courseDTO.getName());
    }

    @Override
    public CourseDTO findByIdAsDTO(int id) {
        Course course = findCourseByIdOrThrow(id);
        LOGGER.info("Retrieved course with ID: {}", id);
        return courseDTOConverter.toCourseDTO(course);
    }

    @Override
    public Page<CourseDTO> findAllAsDTO(Pageable pageable) {
        Page<Course> coursesPage = courseRepository.findAll(pageable);
        LOGGER.info("Retrieved courses. Page: {}, Size: {}, Total count: {}", coursesPage.getNumber(), coursesPage.getSize(),
                coursesPage.getTotalElements());
        return coursesPage.map(courseDTOConverter::toCourseDTO);
    }

    @Transactional
    @Override
    public void deleteById(int id) {
        findCourseByIdOrThrow(id);
        courseRepository.deleteById(id);
        LOGGER.info("Deleted course with ID: {}", id);
    }

    @Transactional
    @Override
    public void removeTeacher(int courseId, int teacherId) {
       Course course = findCourseByIdOrThrow(courseId);
       Teacher teacher = findTeacherByIdOrThrow(teacherId);
       course.getTeachers().remove(teacher);
       courseRepository.save(course);
       LOGGER.debug("Teacher removed from course with ID: {}", courseId);
    }

    @Transactional
    @Override
    public void addTeacher(int courseId, int teacherId) {
        Course course = findCourseByIdOrThrow(courseId);
        Teacher teacher = findTeacherByIdOrThrow(teacherId);
        if (course.getTeachers().contains(teacher)) {
            throw new DuplicateTeacherInCourseException(
                    "Teacher " + teacher.getFirstName() + " " + teacher.getLastName() +
                            " is already assigned to course " + course.getName());
        }
        course.getTeachers().add(teacher);
        courseRepository.save(course);
        LOGGER.debug("Teacher added from course with ID: {}", courseId);
    }

    @Transactional
    @Override
    public void removeGroup(int courseId, int groupId) {
        Course course = findCourseByIdOrThrow(courseId);
        Group group = findGroupByIdOrThrow(groupId);
        course.getGroups().remove(group);
        courseRepository.save(course);
        LOGGER.debug("Group removed from course with ID: {}", courseId);
    }

    @Transactional
    @Override
    public void addGroup(int courseId, int groupId) {
        Course course = findCourseByIdOrThrow(courseId);
        Group group = findGroupByIdOrThrow(groupId);
        if (course.getGroups().contains(group)) {
            throw new DuplicateGroupInCourseException(
                    "Group " + group.getName() + " is already assigned to course " + course.getName());
        }
        course.getGroups().add(group);
        courseRepository.save(course);
        LOGGER.debug("Group added from course with ID: {}", courseId);
    }

    private Course findCourseByIdOrThrow(int id) {
        return courseRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Course", id));
    }

    private Teacher findTeacherByIdOrThrow(int id) {
        return teacherRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Teacher", id));
    }

    private Group findGroupByIdOrThrow(int id) {
        return groupRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Group", id));
    }

    private void checkIfExists(Course course) {
        if (courseRepository.findByName(course.getName()).isPresent()) {
            throw  new CourseExistsException("Course", course.getName());
        }
    }
}
