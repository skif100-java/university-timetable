package ua.com.foxminded.university_schedule.service.impl;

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

import java.util.Optional;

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
    public void save(GroupDTO groupDTO) {
        checkIfExists(groupDTO);
        groupRepository.save(groupDTOConverter.convert(groupDTO));
        LOGGER.info("Group saved");
    }

    @Override
    public Optional<GroupDTO> findByIdAsDTO(int id) {
        findByIdOrThrow(id);
        Optional<Group> group = groupRepository.findById(id);
        LOGGER.info("Retrieved group with ID: {}", id);
        return group.map(groupDTOConverter::convert);
    }

    @Override
    public Page<GroupDTO> findAllAsDTO(Pageable pageable) {
        Page<Group> groups = groupRepository.findAll(pageable);
        LOGGER.info("Retrieved groups. Page: {}, Size: {}, Total count: {}", groups.getNumber(), groups.getSize(),
                groups.getTotalElements());
        return groups.map(groupDTOConverter::convert);
    }

    private void checkIfExists(GroupDTO groupDTO) {
        if (groupRepository.findByName(groupDTO.getName()).isPresent()) {
            throw new EntityAlreadyExistsException("Group", groupDTO.getName());
        }
    }

    private void findByIdOrThrow(int id) {
        groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group", id));
    }
}
