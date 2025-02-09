package ua.com.foxminded.university_schedule.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ua.com.foxminded.university_schedule.model.Course;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupDTO {
    String name;
    List<Course> courses;
}
