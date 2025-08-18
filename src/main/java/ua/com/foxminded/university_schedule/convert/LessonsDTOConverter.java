package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.model.Lesson;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LessonsDTOConverter {

    @Mapping(source = "type", target = "typeLesson")
    @Mapping(source = "teacher", target = "personDTO")
    @Mapping(source = "classroom", target = "classroomDTO")
    @Mapping(source = "groups", target = "groupsDTO")
    @Mapping(source = "course", target = "courseDTO")
    LessonDTO toLessonDTO(Lesson lesson);

    @Mapping(source = "typeLesson", target = "type")
    @Mapping(source = "personDTO", target = "teacher")
    @Mapping(source = "classroomDTO", target = "classroom")
    @Mapping(source = "groupsDTO", target = "groups")
    @Mapping(source = "courseDTO", target = "course")
    Lesson toLesson(LessonDTO lessonDTO);

    List<LessonDTO> toLessonsDTO(List<Lesson> lessons);
}
