package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Course;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    @Test
    void findByName_ShouldReturnCourse_WhenCourseExists() {
        Course expectedCourse = new Course(3, "Programming", "Introduction to programming concepts using Java");

        Optional<Course> foundCourse = courseRepository.findByName(expectedCourse.getName());
        assertTrue(foundCourse.isPresent());

        assertEquals(expectedCourse.getId(), foundCourse.get().getId());
        assertEquals(expectedCourse.getName(), foundCourse.get().getName());
        assertEquals(expectedCourse.getDescription(), foundCourse.get().getDescription());
    }

    @Test
    void findByName_ShouldReturnEmptyCourse_WhenCourseNotExists() {
        Course expectedCourse = new Course(93, "Test Program Code", "Testing code");

        Optional<Course> foundCourse = courseRepository.findByName(expectedCourse.getName());
        assertTrue(foundCourse.isEmpty());
    }
}