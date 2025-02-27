package ua.com.foxminded.university_schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.model.Course;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Integer> {

    Optional<Lesson> findByTeacherAndStartTimeAndEndTimeAndClassroomAndCourse(Teacher teacher,
                                                                              LocalDateTime startTime,
                                                                              LocalDateTime endTime,
                                                                              Classroom classroom,
                                                                              Course course);
}
