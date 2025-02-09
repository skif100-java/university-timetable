package ua.com.foxminded.university_schedule.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClassroomDTO {

    int roomNumber;
    int floor;
}
