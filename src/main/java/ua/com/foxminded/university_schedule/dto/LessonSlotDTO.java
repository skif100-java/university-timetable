package ua.com.foxminded.university_schedule.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Duration;
import java.time.LocalTime;

@Data
@Builder
public class LessonSlotDTO {

    private int number;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean hasLesson;
    private LessonDTO lesson;
    private Duration breakDuration;
}
