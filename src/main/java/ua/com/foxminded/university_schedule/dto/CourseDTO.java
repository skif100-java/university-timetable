package ua.com.foxminded.university_schedule.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CourseDTO {

    private int id;
    private String name;
    private String description;
}
