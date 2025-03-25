package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.model.Student;

@Mapper(componentModel = "spring", uses = {GroupDTOConverter.class})
public interface StudentDTOConverter {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "group", target = "groupDTO")
    StudentDTO toStudentDTO(Student student);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "groupDTO", target = "group")
    Student toStudent(StudentDTO studentDTO);
}