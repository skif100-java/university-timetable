package ua.com.foxminded.university_schedule.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LessonDTO {

    private int id;
    private String typeLesson;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private PersonDTO personDTO;
    private ClassroomDTO classroomDTO;
    private List<GroupDTO> groupsDTO;
    private CourseDTO courseDTO;
}
