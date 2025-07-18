package ua.com.foxminded.university_schedule.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LessonDTO {

    private Integer id;
    private String typeLesson;

    @NotNull(message = "Start time is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    @Future(message = "Start time must be in the future")
    private LocalDateTime endTime;

    private PersonDTO personDTO;
    private ClassroomDTO classroomDTO;

    @NotEmpty(message = "At least one group must be selected")
    private List<GroupDTO> groupsDTO;

    private CourseDTO courseDTO;
}
