package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.model.Classroom;

@Mapper(componentModel = "spring")
public interface ClassroomDTOConverter {

    @Mapping(source = "lessons", target = "lessonsDTO")
    ClassroomDTO toClassroomDTO(Classroom classroom);

    @Mapping(source = "lessonsDTO", target = "lessons")
    Classroom toClassroom(ClassroomDTO classroomDTO);
}
