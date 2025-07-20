package ua.com.foxminded.university_schedule.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.service.GroupService;

@Component
public class StringToGroupDTOConverter implements Converter<String, GroupDTO> {

    private final GroupService groupService;

    public StringToGroupDTOConverter(GroupService groupService) {
        this.groupService = groupService;
    }

    @Override
    public GroupDTO convert(String source) {
        if (source == null || source.isEmpty()) {
            return null;
        }
        try {
            int id = Integer.parseInt(source);
            return groupService.findByIdAsDTO(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
