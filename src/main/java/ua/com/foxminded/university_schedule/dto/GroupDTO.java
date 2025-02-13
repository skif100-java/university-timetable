package ua.com.foxminded.university_schedule.dto;

import lombok.Data;
import ua.com.foxminded.university_schedule.model.Course;

import java.util.List;

@Data
public class GroupDTO {

    private  String name;
    private List<Course> courses;
}
