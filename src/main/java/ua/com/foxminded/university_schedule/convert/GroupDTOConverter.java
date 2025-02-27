package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.model.Group;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class GroupDTOConverter implements Converter<Group, GroupDTO> {

   private final CourseDTOConverter courseDTOConverter;
   private final StudentToPersonDTOConverter studentToPersonDTOConverter;
   private final ModelMapper modelMapper;

    public GroupDTOConverter(CourseDTOConverter courseDTOConverter,
                             StudentToPersonDTOConverter studentToPersonDTOConverter,
                             ModelMapper modelMapper) {
        this.courseDTOConverter = courseDTOConverter;
        this.studentToPersonDTOConverter = studentToPersonDTOConverter;
        this.modelMapper = modelMapper;
    }

    public Group convert(GroupDTO groupDTO) {
        return modelMapper.map(groupDTO, Group.class);
    }

    @Override
    public GroupDTO convert(Group group) {
        GroupDTO groupDTO = new GroupDTO();
        groupDTO.setName(group.getName());
        groupDTO.setCoursesDTO(courseDTOConverter.convertCourses(group.getCourses()));
        groupDTO.setPersonsDTO(studentToPersonDTOConverter.convertStudents(group.getStudents()));
        return groupDTO;
    }

    public List<GroupDTO> convertGroups(List<Group> groups) {
        return groups.stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }
}
