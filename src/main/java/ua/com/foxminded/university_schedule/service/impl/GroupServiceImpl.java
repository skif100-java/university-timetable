package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.GroupDTOConverter;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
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

    @Override
    @Transactional
    public void save(GroupDTO groupDTO) {
        Group group = groupDTOConverter.toGroup(groupDTO);
        checkIfExists(group);
        groupRepository.save(group);
        LOGGER.info("Group saved");
    }

    @Override
    public GroupDTO findByIdAsDTO(int id) {
        Group group = findByIdOrThrow(id);
        LOGGER.info("Retrieved group with ID: {}", id);
        return groupDTOConverter.toGroupDTO(group);
    }

    @Override
    public List<GroupDTO> findAllAsDTO() {
        List<Group> groups = groupRepository.findAll();
        LOGGER.info("Retrieved groups. Total count: {}", groups.size());
        return groupDTOConverter.toGroupsDTO(groups);
    }

    @Override
    public Page<GroupDTO> findAllAsDTO(Pageable pageable) {
        Page<Group> groups = groupRepository.findAll(pageable);
        LOGGER.info("Retrieved groups. Page: {}, Size: {}, Total count: {}", groups.getNumber(), groups.getSize(),
                groups.getTotalElements());
        return groups.map(groupDTOConverter::toGroupDTO);
    }

    @Transactional
    @Override
    public void deleteById(int id) {
        findByIdOrThrow(id);
        groupRepository.deleteById(id);
        LOGGER.info("Deleted group with ID: {}", id);
    }

    private void checkIfExists(Group group) {
        if (groupRepository.findByName(group.getName()).isPresent()) {
            throw new EntityAlreadyExistsException("Group", group.getName());
        }
    }

    private Group findByIdOrThrow(int id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group", id));
    }
}
