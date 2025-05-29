package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CourseDTOConverter.class, LessonsDTOConverter.class})
public interface TeacherDTOConverter {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "courses", target = "coursesDTO")
    @Mapping(source = "lessons", target = "lessonsDTO")
    TeacherDTO toTeacherDTO(Teacher teacher);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "coursesDTO", target = "courses")
    @Mapping(source = "lessonsDTO", target = "lessons")
    Teacher toTeacher(TeacherDTO teacherDTO);

    List<TeacherDTO> toListTeacher(List<Teacher> teachersList);
}
