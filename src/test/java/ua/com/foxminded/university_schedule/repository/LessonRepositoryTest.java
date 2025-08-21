package ua.com.foxminded.university_schedule.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Group;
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

        Group group = new Group();
        group.setId(1);
        group.setName("CS-101");

        Lesson lesson1 = new Lesson();
        lesson1.setTeacher(teacher);
        lesson1.setStartTime(LocalDateTime.of(2025, 1, 10, 9, 0));
        lesson1.setEndTime(LocalDateTime.of(2025, 1, 10, 9, 45));
        lesson1.setType(LessonType.LECTURE);
        lesson1.setGroups(List.of(group));

        Lesson lesson2 = new Lesson();
        lesson2.setTeacher(teacher);
        lesson2.setStartTime(LocalDateTime.of(2025, 1, 10, 8, 0));
        lesson2.setEndTime(LocalDateTime.of(2025, 1, 10, 8, 45));
        lesson2.setType(LessonType.PRACTICE);
        lesson2.setGroups(List.of(group));

        Lesson lesson3 = new Lesson();
        lesson3.setTeacher(teacher);
        lesson3.setStartTime(LocalDateTime.of(2025, 1, 11, 10, 0));
        lesson3.setEndTime(LocalDateTime.of(2025, 1, 11, 10, 45));
        lesson3.setType(LessonType.LAB);

        lessonRepository.saveAll(List.of(lesson1, lesson2, lesson3));

        LocalDateTime start = LocalDateTime.of(2025, 1, 10, 7, 0);
        LocalDateTime end = LocalDateTime.of(2025, 1, 10, 23, 0);

        List<Lesson> result = lessonRepository.findLessonsForGroupBetween(group.getId(), start, end);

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

    @Test
    void findLessonsForGroupBetween_ShouldReturnLessonsForGroup_WhenLessonsExistInTimeRange() {
        Teacher teacher = new Teacher();
        teacher.setId(12);
        teacher.setFirstName("Alisa");
        teacher.setLastName("Tulo");

        Group group = new Group();
        group.setId(1);
        group.setName("CS-101");

        Course course = new Course();
        course.setId(1);
        course.setName("Computer Science");

        Lesson lesson1 = new Lesson();
        lesson1.setTeacher(teacher);
        lesson1.setCourse(course);
        lesson1.setStartTime(LocalDateTime.of(2025, 2, 10, 9, 0));
        lesson1.setEndTime(LocalDateTime.of(2025, 2, 10, 9, 45));
        lesson1.setType(LessonType.LECTURE);
        lesson1.setGroups(List.of(group));

        Lesson lesson2 = new Lesson();
        lesson2.setTeacher(teacher);
        lesson2.setCourse(course);
        lesson2.setStartTime(LocalDateTime.of(2025, 2, 10, 10, 0));
        lesson2.setEndTime(LocalDateTime.of(2025, 2, 10, 10, 45));
        lesson2.setType(LessonType.PRACTICE);
        lesson2.setGroups(List.of(group));

        Lesson lesson3 = new Lesson();
        lesson3.setTeacher(teacher);
        lesson3.setCourse(course);
        lesson3.setStartTime(LocalDateTime.of(2025, 2, 11, 9, 0));
        lesson3.setEndTime(LocalDateTime.of(2025, 2, 11, 9, 45));
        lesson3.setType(LessonType.LAB);
        lesson3.setGroups(List.of(group));

        lessonRepository.saveAll(List.of(lesson1, lesson2, lesson3));

        LocalDateTime start = LocalDateTime.of(2025, 2, 10, 8, 0);
        LocalDateTime end = LocalDateTime.of(2025, 2, 10, 23, 0);

        List<Lesson> result = lessonRepository.findLessonsForGroupBetween(1, start, end);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStartTime()).isEqualTo(lesson1.getStartTime());
        assertThat(result.get(0).getType()).isEqualTo(LessonType.LECTURE);
        assertThat(result.get(0).getGroups()).contains(group);
        assertThat(result.get(1).getStartTime()).isEqualTo(lesson2.getStartTime());
        assertThat(result.get(1).getType()).isEqualTo(LessonType.PRACTICE);
        assertThat(result.get(1).getGroups()).contains(group);
    }

    @Test
    void findLessonsForGroupBetween_ShouldReturnEmptyList_WhenNoLessonsExistForGroup() {
        LocalDateTime start = LocalDateTime.of(2025, 3, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2025, 3, 1, 18, 0);
        int nonExistentGroupId = 999;

        List<Lesson> result = lessonRepository.findLessonsForGroupBetween(nonExistentGroupId, start, end);

        assertThat(result).isEmpty();
    }

    @Test
    void findLessonsForTeacherBetween_ShouldReturnLessonsForTeacher_WhenLessonsExistInTimeRange() {

        Teacher teacher = new Teacher();
        teacher.setId(4);
        teacher.setFirstName("Bob");
        teacher.setLastName("Brown");

        Course course = new Course();
        course.setId(2);
        course.setName("Mathematics");

        Lesson lesson = new Lesson();
        lesson.setTeacher(teacher);
        lesson.setCourse(course);
        lesson.setStartTime(LocalDateTime.of(2025, 3, 15, 9, 0));
        lesson.setEndTime(LocalDateTime.of(2025, 3, 15, 9, 45));
        lesson.setType(LessonType.LAB);


        lessonRepository.saveAll(List.of(lesson));

        LocalDateTime start = LocalDateTime.of(2025, 3, 15, 7, 0);
        LocalDateTime end = LocalDateTime.of(2025, 3, 15, 23, 0);

        List<Lesson> result = lessonRepository.findLessonsForTeacherBetween(4, start, end);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStartTime()).isEqualTo(lesson.getStartTime());
        assertThat(result.get(0).getTeacher().getId()).isEqualTo(4);
        assertThat(result.get(0).getType()).isEqualTo(LessonType.LAB);

    }

    @Test
    void findLessonsForTeacherBetween_ShouldReturnEmptyList_WhenNoLessonsExistForTeacher() {
        LocalDateTime start = LocalDateTime.of(2025, 4, 1, 8, 0);
        LocalDateTime end = LocalDateTime.of(2025, 4, 1, 18, 0);
        int nonExistentTeacherId = 999;

        List<Lesson> result = lessonRepository.findLessonsForTeacherBetween(nonExistentTeacherId, start, end);

        assertThat(result).isEmpty();
    }
}