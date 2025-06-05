package ua.com.foxminded.university_schedule.convert;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.model.Group;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GroupDTOConverter {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "courses", target = "coursesDTO")
    @Mapping(source = "students", target = "personsDTO")
    GroupDTO toGroupDTO(Group group);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "coursesDTO", target = "courses")
    @Mapping(source = "personsDTO", target = "students")
    Group toGroup(GroupDTO groupDTO);

    List<GroupDTO> toGroupsDTO(List<Group> groups);
}