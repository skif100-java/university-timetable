package ua.com.foxminded.university_schedule.dto;

import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ClassroomDTO {

   private int roomNumber;
   private int floor;
}
