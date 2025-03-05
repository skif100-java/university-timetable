package ua.com.foxminded.university_schedule.dto;

import lombok.*;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClassroomDTO {

   private String name;
   private int floor;
   private List<LessonDTO> lessonsDTO;
}
