package ua.com.foxminded.university_schedule.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    private PersonDTO personDTO;
    private ClassroomDTO classroomDTO;

//    @NotEmpty(message = "At least one group must be selected")
    private List<GroupDTO> groupsDTO;

    private CourseDTO courseDTO;
}
