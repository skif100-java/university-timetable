package ua.com.foxminded.university_schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Integer> {

    Optional<Lesson> findByTeacherAndStartTime(Teacher teacher, LocalDateTime startTime);

    List<Lesson> findByStartTimeBetweenOrderByStartTimeAsc(LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT l FROM Lesson l JOIN l.groups g WHERE g.id = :groupId AND l.startTime BETWEEN :start AND :end ORDER BY l.startTime" )
    List<Lesson> findLessonsForGroupBetween(@Param("groupId") int groupId,
                                            @Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    @Query("SELECT l FROM Lesson l WHERE l.teacher.id = :teacherId AND l.startTime BETWEEN :start AND :end ORDER BY l.startTime" )
    List<Lesson> findLessonsForTeacherBetween(@Param("teacherId") int teacherId,
                                            @Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);
}
