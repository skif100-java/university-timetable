package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.com.foxminded.university_schedule.convert.CourseDTOConverter;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.exeption.*;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.CourseRepository;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository mockCourseRepository;

    @Mock
    private CourseDTOConverter mockCourseDTOConverter;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private GroupRepository groupRepository;

    @InjectMocks
    private CourseServiceImpl courseServiceImpl;

    private Course course;
    private CourseDTO courseDTO;
    private final int courseId = 21;
    private final String courseName = "Computer Science";

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(courseId);
        course.setName(courseName);

        courseDTO = new CourseDTO();
        courseDTO.setName(courseName);
        courseDTO.setDescription("The study of algorithms, computing systems, and data processing");
    }

    @Test
    void save_ShouldSavedCourse_WhenCourseDoesNotExistsIntoDatabase() {
        when(mockCourseDTOConverter.toCourse(courseDTO)).thenReturn(course);
        when(mockCourseRepository.findByName(courseName)).thenReturn(Optional.empty());

        courseServiceImpl.save(courseDTO);

        verify(mockCourseDTOConverter).toCourse(courseDTO);
        verify(mockCourseRepository).findByName(courseName);
        verify(mockCourseRepository).save(course);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenCourseExistsIntoDatabase() {
        when(mockCourseDTOConverter.toCourse(courseDTO)).thenReturn(course);
        when(mockCourseRepository.findByName(courseName)).thenReturn(Optional.of(course));

        CourseExistsException exception = assertThrows(CourseExistsException.class,
                () -> courseServiceImpl.save(courseDTO));

        assertEquals("Course with " + courseName + " already exists.", exception.getMessage());
        verify(mockCourseRepository, never()).save(course);
    }

    @Test
    void findByIdAsDTO_ShouldReturnCourseDTO_WhenCourseExists() {
        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(mockCourseDTOConverter.toCourseDTO(course)).thenReturn(courseDTO);

        CourseDTO result = courseServiceImpl.findByIdAsDTO(courseId);

        assertNotNull(result);
        assertEquals(course.getName(), result.getName());

        verify(mockCourseRepository).findById(courseId);
        verify(mockCourseDTOConverter).toCourseDTO(course);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenCourseDoesNotExists() {
        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> courseServiceImpl.findByIdAsDTO(courseId));

        assertEquals("Course with ID " + courseId + " not found.", exception.getMessage());

        verify(mockCourseRepository).findById(courseId);
        verify(mockCourseDTOConverter, never()).toCourseDTO(course);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfCourse_WhenCourseExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Course> courses = List.of(course);
        Page<Course> expectedPage = new PageImpl<>(courses, pageable, courses.size());

        when(mockCourseRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockCourseDTOConverter.toCourseDTO(course)).thenReturn(courseDTO);

        Page<CourseDTO> recivedPage = courseServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getName(), recivedPage.getContent().get(0).getName());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeleteCourse_WhenCourseExists() {
        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));

        courseServiceImpl.deleteById(courseId);

        verify(mockCourseRepository).findById(courseId);
        verify(mockCourseRepository).deleteById(courseId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenCourseDoesNotExists() {
        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> courseServiceImpl.deleteById(courseId));

        assertEquals("Course with ID " + courseId + " not found.", exception.getMessage());
        verify(mockCourseRepository).findById(courseId);
        verify(mockCourseRepository, never()).deleteById(courseId);
    }

    @Test
    void saveNewCourse_ShouldSavedNewCourse_WhenNameNotExistsIntoDatabase() {
        String extendNameCourse = "Computer Science";
        String extendDescriptionCourse = "The study of algorithms, computing systems, and data processing";

        when(mockCourseRepository.findByName(extendNameCourse)).thenReturn(Optional.empty());

        courseServiceImpl.saveNewCourse(courseDTO);

        ArgumentCaptor<Course> captorCourse = ArgumentCaptor.forClass(Course.class);
        verify(mockCourseRepository).save(captorCourse.capture());
        Course savedCourse = captorCourse.getValue();

        assertEquals(extendNameCourse, savedCourse.getName());
        assertEquals(extendDescriptionCourse, savedCourse.getDescription());
        assertTrue(savedCourse.getTeachers().isEmpty());
        assertTrue(savedCourse.getGroups().isEmpty());
    }

    @Test
    void saveNewCourse_ShouldThrowException_WhenCourseNameExistsIntoDatabase() {
        when(mockCourseRepository.findByName(courseName)).thenReturn(Optional.of(course));

        CourseExistsException exception = assertThrows(CourseExistsException.class,
                () -> courseServiceImpl.saveNewCourse(courseDTO));
        assertEquals("Course with Computer Science already exists.", exception.getMessage());
    }

    @Test
    void update_ShouldUpdatedCourse_WhenCourseIsExists() {

        when(mockCourseDTOConverter.toCourse(courseDTO)).thenReturn(course);

        courseServiceImpl.update(courseDTO);

        verify(mockCourseDTOConverter).toCourse(courseDTO);
        verify(mockCourseRepository).save(course);
    }

    @Test
    void removeTeacher_ShouldRemovedTeacherFromCourse_WhenTeacherIsAssignedToCourse() {
        Teacher teacher = new Teacher();
        teacher.setId(45);
        teacher.setFirstName("Karl");
        teacher.setLastName("Nigan");
        teacher.setEmail("karlnigan@mail.com");

        course.setTeachers(new ArrayList<>(List.of(teacher)));

        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(teacher.getId())).thenReturn(Optional.of(teacher));

        courseServiceImpl.removeTeacher(courseId, teacher.getId());

        assertFalse(course.getTeachers().contains(teacher));
        verify(mockCourseRepository).save(course);
    }

    @Test
    void addTeacher_ShouldAddedTeacherToCourse_WhenTeacherNotAssignedToCourse() {
        Teacher teacher = new Teacher();
        teacher.setId(45);
        teacher.setFirstName("Karl");
        teacher.setLastName("Nigan");
        teacher.setEmail("karlnigan@mail.com");

        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(teacher.getId())).thenReturn(Optional.of(teacher));

        courseServiceImpl.addTeacher(courseId, teacher.getId());
        assertTrue(course.getTeachers().contains(teacher));
        verify(mockCourseRepository).save(course);
    }

    @Test
    void addTeacher_ShouldThrowException_WhenTeacherIsAssignedToCourse() {
        Teacher teacher = new Teacher();
        teacher.setId(45);
        teacher.setFirstName("Karl");
        teacher.setLastName("Nigan");
        teacher.setEmail("karlnigan@mail.com");
        course.getTeachers().add(teacher);

        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(teacher.getId())).thenReturn(Optional.of(teacher));
        DuplicateTeacherInCourseException exception = assertThrows(DuplicateTeacherInCourseException.class,
                () -> courseServiceImpl.addTeacher(courseId, teacher.getId()));

        assertEquals("Teacher Karl Nigan is already assigned to course Computer Science", exception.getMessage());
        verify(mockCourseRepository, never()).save(course);
    }

    @Test
    void removeGroup_ShouldRemovedGroupFromCourse_WhenGroupIsAssignedToCourse() {
        Group group = new Group();
        group.setId(16);
        group.setName("QA-12");

        course.getGroups().add(group);

        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(groupRepository.findById(group.getId())).thenReturn(Optional.of(group));

        courseServiceImpl.removeGroup(courseId, group.getId());

        assertFalse(course.getGroups().contains(group));
        verify(mockCourseRepository).save(course);
    }

    @Test
    void addGroup_ShouldAddedGroupToCourse_WhenGroupNotAssignedToCourse() {
        Group group = new Group();
        group.setId(16);
        group.setName("QA-12");

        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(groupRepository.findById(group.getId())).thenReturn(Optional.of(group));

        courseServiceImpl.addGroup(courseId, group.getId());

        assertTrue(course.getGroups().contains(group));
        verify(mockCourseRepository).save(course);
    }

    @Test
    void addGroup_ShouldThrowException_WhenGroupIsAssignedToCourse() {
        Group group = new Group();
        group.setId(16);
        group.setName("QA-12");
        course.getGroups().add(group);

        when(mockCourseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(groupRepository.findById(group.getId())).thenReturn(Optional.of(group));

        DuplicateGroupInCourseException exception = assertThrows(DuplicateGroupInCourseException.class,
                () -> courseServiceImpl.addGroup(courseId, group.getId()));

       assertEquals("Group QA-12 is already assigned to course Computer Science", exception.getMessage());
        verify(mockCourseRepository, never()).save(course);
    }
}