package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static ua.com.foxminded.university_schedule.model.enums.Role.TEACHER;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void findCoursesByTeacher_ShouldGetListCoursesOfTeacher_WhenTeacherHasTheseCourses() {
        int teacherId = 4;
        List<Course> expectedCourses = new ArrayList<>();
        expectedCourses.add(new Course(2, "Physics",
               "Basic principles of mechanics and thermodynamics"));
       List<Course> foundCourses = teacherRepository.findCoursesByTeacher(teacherId);
       assertThat(foundCourses).isNotEmpty()
               .hasSize(1);
       assertEquals(expectedCourses.get(0).getId(), foundCourses.get(0).getId());
       assertEquals(expectedCourses.get(0).getName(), foundCourses.get(0).getName());
       assertEquals(expectedCourses.get(0).getDescription(), foundCourses.get(0).getDescription());
    }

    @Test
    void findCoursesByTeacher_ShouldGetEmpty_WhenTeacherHasNotTheseCourses() {
        int teacherId = 3;
        List<Course> foundCourses = teacherRepository.findCoursesByTeacher(teacherId);
        assertThat(foundCourses).isEmpty();

    }

    @Test
    void findByEmail_ShouldReturnTeacher_WhenEmailExists() {
        Teacher expectedTeacher = new Teacher(12,"Alisa", "Tulo", "alisatulo@example.com", TEACHER,
                "{bcrypt}$2a$10$/Evl5Mm6zYUx6oDB/vLImeTRch8..Gm9gH4AsEE43nZ1Cc1JCvyf6", "Doctor of Science");
        Optional<Teacher> foundTeacher = teacherRepository.findByEmail(expectedTeacher.getEmail());

        assertTrue(foundTeacher.isPresent());
        assertEquals(expectedTeacher.getFirstName(), foundTeacher.get().getFirstName());
        assertEquals(expectedTeacher.getLastName(), foundTeacher.get().getLastName());
        assertEquals(expectedTeacher.getEmail(), foundTeacher.get().getEmail());
        assertEquals(expectedTeacher.getPassword(), foundTeacher.get().getPassword());
        assertEquals(expectedTeacher.getRole(), foundTeacher.get().getRole());
    }

    @Test
    void findByEmail_ShouldReturnEmpty_WhenEmailNotExists() {
        String expectedEmail = "testmail@example.com";
        Optional<Teacher> foundTeacher = teacherRepository.findByEmail(expectedEmail);
        assertTrue(foundTeacher.isEmpty());
    }
}
