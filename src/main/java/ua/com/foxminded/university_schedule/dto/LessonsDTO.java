package ua.com.foxminded.university_schedule.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.model.Teacher;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LessonsDTO {

    private Integer id;
    private String typeLesson;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Teacher teacher;
    private Classroom classroom;
}
