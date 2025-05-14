package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static ua.com.foxminded.university_schedule.model.enums.Role.TEACHER;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LessonRepositoryTest {

    @Autowired
    private LessonRepository lessonRepository;

    @Test
    void findByTeacherAndStartTime_ShouldReturnLesson_WhenAllParametersExists() {

        LocalDateTime expectedTime = LocalDateTime.of(2025, 4, 22, 8, 0, 0);
        Teacher expectedTeacher = new Teacher(2, "Janes", "Smith", "janesmith@example.com", TEACHER,
                "{bcrypt}$2a$10$/S/1vPdUIhWmX/dWHT/hxOL1NobCKsHsGc8UpMVpXMSHmD/xFQGqa", "Professor");

        Optional<Lesson> foundLesson = lessonRepository.findByTeacherAndStartTime(expectedTeacher, expectedTime);
        assertTrue(foundLesson.isPresent());

        assertEquals(expectedTime, foundLesson.get().getStartTime());
        assertEquals(expectedTeacher.getId(), foundLesson.get().getTeacher().getId());
        assertEquals(expectedTeacher.getFirstName(), foundLesson.get().getTeacher().getFirstName());
        assertEquals(expectedTeacher.getLastName(), foundLesson.get().getTeacher().getLastName());
        assertEquals(expectedTeacher.getEmail(), foundLesson.get().getTeacher().getEmail());
        assertEquals(expectedTeacher.getRole(), foundLesson.get().getTeacher().getRole());
        assertEquals(expectedTeacher.getPassword(), foundLesson.get().getTeacher().getPassword());
        assertEquals(expectedTeacher.getDegree(), foundLesson.get().getTeacher().getDegree());
    }

    @Test
    void findByTeacherAndStartTime_ShouldReturnNotExistsLesson_WhenTeacherNotExists() {
        LocalDateTime expectedTime = LocalDateTime.of(1970, 1, 1, 8, 0, 0);
        Teacher expectedTeacher = new Teacher(12,"Alisa", "Tulo", "alisatulo@example.com", TEACHER,
                "{bcrypt}$2a$10$Q8Rnp.JOiH25vUwyRXFBGOFO7nUltuu9yQSJthNAFu8lRZlErjpvq", "Doctor of Science");
        Optional<Lesson> foundLesson = lessonRepository.findByTeacherAndStartTime(expectedTeacher, expectedTime);
        assertTrue(foundLesson.isEmpty());
    }
}