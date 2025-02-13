package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.GroupDTOConverter;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.service.GroupService;

import java.util.List;

@Service
public class GroupServiceImpl implements GroupService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GroupServiceImpl.class);

    private final GroupRepository groupRepository;
    private final GroupDTOConverter groupDTOConverter;

    public GroupServiceImpl(GroupRepository groupRepository, GroupDTOConverter groupDTOConverter) {
        this.groupRepository = groupRepository;
        this.groupDTOConverter = groupDTOConverter;
    }

    private List<Group> findAll() {
        List<Group> groups = groupRepository.findAll();
        LOGGER.info("Retrieved all groups. Total count: {}", groups.size());
        return groups;
    }

    @Override
    public List<Group> getAll() {
        return findAll();
    }

    @Override
    public List<GroupDTO> getAllAsDTO() {
        return groupDTOConverter.convertGroupsToDTO(findAll());
    }
}
