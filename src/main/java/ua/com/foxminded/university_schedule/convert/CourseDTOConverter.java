package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.model.Course;

@Mapper(componentModel = "spring")
public interface CourseDTOConverter {

   @Mapping(source = "id", target = "id")
   CourseDTO toCourseDTO(Course course);

   @Mapping(source = "id", target = "id")
   Course toCourse(CourseDTO courseDTO);
}
