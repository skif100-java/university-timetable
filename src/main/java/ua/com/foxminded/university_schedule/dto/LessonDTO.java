package ua.com.foxminded.university_schedule.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LessonDTO {

    private Integer id;
    private String typeLesson;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private PersonDTO personDTO;
    private ClassroomDTO classroomDTO;
    private List<GroupDTO> groupsDTO;
    private CourseDTO courseDTO;
}
