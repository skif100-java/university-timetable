package ua.com.foxminded.university_schedule.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class DailyScheduleDTO {

    private LocalDate date;
    private String dayOfWeek;
    private List<LessonSlotDTO> slots;
}
