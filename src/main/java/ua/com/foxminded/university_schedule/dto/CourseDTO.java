package ua.com.foxminded.university_schedule.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CourseDTO {

    private String name;
    private String description;
}
