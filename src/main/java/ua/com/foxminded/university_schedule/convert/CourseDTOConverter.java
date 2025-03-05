package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.model.Course;

@Mapper(componentModel = "spring")
public interface CourseDTOConverter {

   CourseDTO toCourseDTO(Course course);

   Course toCourse(CourseDTO courseDTO);
}
