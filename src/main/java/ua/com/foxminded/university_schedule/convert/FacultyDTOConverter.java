package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.model.Faculty;

@Mapper(componentModel = "spring", uses = {GroupDTOConverter.class})
public interface FacultyDTOConverter {

    @Mapping(source = "groups", target = "groupsDTO")
    FacultyDTO toFacultyDTO(Faculty faculty);

    @Mapping(source = "groupsDTO", target = "groups")
    Faculty toFaculty(FacultyDTO facultyDTO);

}
