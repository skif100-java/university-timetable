package ua.com.foxminded.university_schedule.dto;

import lombok.*;

import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClassroomDTO {

   private int id;
   private String name;
   private int floor;
   private List<LessonDTO> lessonsDTO;

   public ClassroomDTO(String name, int floor) {
      this.name = name;
      this.floor = floor;
   }
}
