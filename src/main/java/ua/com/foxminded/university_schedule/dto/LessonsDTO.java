package ua.com.foxminded.university_schedule.dto;

import lombok.*;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.model.Teacher;
import java.time.LocalDateTime;

@Data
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
