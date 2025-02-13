package ua.com.foxminded.university_schedule.convert;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.model.Group;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class GroupDTOConverter {

    private final ModelMapper modelMapper;

    public GroupDTOConverter(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public GroupDTO convertToDTO(Group group) {
        return modelMapper.map(group, GroupDTO.class);
    }

    public List<GroupDTO> convertGroupsToDTO(List<Group> groups) {
        return groups.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
