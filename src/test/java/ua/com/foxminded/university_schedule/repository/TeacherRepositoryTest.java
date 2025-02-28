package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Course;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TeacherRepositoryTest {

    @Autowired
    private TeacherRepository teacherRepository;

    @Test
    void findByCourses_ShouldGetListCoursesOfTeacher_WhenTeacherHasTheseCourses() {
        int teacherId = 4;
        List<Course> expectedCourses = new ArrayList<>();
        expectedCourses.add(new Course(2, "Physics",
               "Basic principles of mechanics and thermodynamics"));
       List<Course> foundCourses = teacherRepository.findCoursesByTeacher(teacherId);
       assertThat(expectedCourses).isNotEmpty()
               .hasSize(1);
       assertEquals(expectedCourses.get(0).getId(), foundCourses.get(0).getId());
       assertEquals(expectedCourses.get(0).getName(), foundCourses.get(0).getName());
       assertEquals(expectedCourses.get(0).getDescription(), foundCourses.get(0).getDescription());
    }
}
