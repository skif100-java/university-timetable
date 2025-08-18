package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.model.enums.LessonType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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
        Teacher expectedTeacher = new Teacher(2, "Jane", "Smith", "janesmith@example.com", TEACHER,
                "$2a$10$/S/1vPdUIhWmX/dWHT/hxOL1NobCKsHsGc8UpMVpXMSHmD/xFQGqa", "Professor");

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
                "$2a$10$Q8Rnp.JOiH25vUwyRXFBGOFO7nUltuu9yQSJthNAFu8lRZlErjpvq", "Doctor of Science");
        Optional<Lesson> foundLesson = lessonRepository.findByTeacherAndStartTime(expectedTeacher, expectedTime);
        assertTrue(foundLesson.isEmpty());
    }

    @Test
    void findByStartTimeBetweenOrderByStartTimeAsc_ShouldReturnLessonsWithinRangeSorted_WhenLessonsExists() {
        Teacher teacher = new Teacher();
        teacher.setId(2);

        Lesson lesson1 = new Lesson();
        lesson1.setTeacher(teacher);
        lesson1.setStartTime(LocalDateTime.of(2025, 1, 10, 9, 0));
        lesson1.setEndTime(LocalDateTime.of(2025, 1, 10, 9, 45));
        lesson1.setType(LessonType.LECTURE);

        Lesson lesson2 = new Lesson();
        lesson2.setTeacher(teacher);
        lesson2.setStartTime(LocalDateTime.of(2025, 1, 10, 8, 0));
        lesson2.setEndTime(LocalDateTime.of(2025, 1, 10, 8, 45));
        lesson2.setType(LessonType.PRACTICE);

        Lesson lesson3 = new Lesson();
        lesson3.setTeacher(teacher);
        lesson3.setStartTime(LocalDateTime.of(2025, 1, 11, 10, 0));
        lesson3.setEndTime(LocalDateTime.of(2025, 1, 11, 10, 45));
        lesson3.setType(LessonType.LAB);

        lessonRepository.saveAll(List.of(lesson1, lesson2, lesson3));

        LocalDateTime start = LocalDateTime.of(2025, 1, 10, 7, 0);
        LocalDateTime end = LocalDateTime.of(2025, 1, 10, 23, 0);

        List<Lesson> result = lessonRepository.findByStartTimeBetweenOrderByStartTimeAsc(start, end);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStartTime()).isEqualTo(lesson2.getStartTime());
        assertThat(result.get(0).getEndTime()).isEqualTo(lesson2.getEndTime());
        assertThat(result.get(0).getTeacher().getId()).isEqualTo(lesson2.getTeacher().getId());
        assertThat(result.get(0).getType()).isEqualTo(lesson2.getType());
        assertThat(result.get(1).getStartTime()).isEqualTo(lesson1.getStartTime());
        assertThat(result.get(1).getEndTime()).isEqualTo(lesson1.getEndTime());
        assertThat(result.get(1).getTeacher().getId()).isEqualTo(lesson1.getTeacher().getId());
        assertThat(result.get(1).getType()).isEqualTo(lesson1.getType());
    }
}