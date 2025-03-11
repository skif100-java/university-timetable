package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.com.foxminded.university_schedule.convert.CourseDTOConverter;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.repository.CourseRepository;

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

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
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
    void deleteById_ShouldGetDeletedCourse_WhenCourseIsExists() {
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
}