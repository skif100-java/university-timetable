package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.model.Course;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CourseDTOConverter {

    private final ModelMapper modelMapper;

    public CourseDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public CourseDTO convert(Course course) {
        return modelMapper.map(course, CourseDTO.class);
    }

    public Course convert(CourseDTO courseDTO) {
        return modelMapper.map(courseDTO, Course.class);
    }

    public List<CourseDTO> convertCourses(List<Course> courses) {
        return courses.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
