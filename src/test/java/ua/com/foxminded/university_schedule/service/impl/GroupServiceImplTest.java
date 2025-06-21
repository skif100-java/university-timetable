package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.com.foxminded.university_schedule.convert.GroupDTOConverter;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.GroupExistsException;
import ua.com.foxminded.university_schedule.exeption.StudentNotFoundException;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.repository.GroupRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceImplTest {

    @Mock
    private GroupRepository mockGroupRepository;

    @Mock
    private GroupDTOConverter mockGroupDTOConverter;

    @InjectMocks
    private GroupServiceImpl groupServiceImpl;

    private Group group;
    private GroupDTO groupDTO;
    private final int groupId = 21;
    private final String groupName = "ML-09";

    @BeforeEach
    void setUp() {
        group = new Group();
        group.setId(groupId);
        group.setName(groupName);

        groupDTO = new GroupDTO();
        groupDTO.setName(groupName);
    }

    @Test
    void save_ShouldSavedGroup_WhenGroupDoesNotExistsIntoDatabase() {
        when(mockGroupDTOConverter.toGroup(groupDTO)).thenReturn(group);
        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.empty());

        groupServiceImpl.save(groupDTO);

        verify(mockGroupDTOConverter).toGroup(groupDTO);
        verify(mockGroupRepository).findByName(groupName);
        verify(mockGroupRepository).save(group);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenGroupExistsIntoDatabase() {
        when(mockGroupDTOConverter.toGroup(groupDTO)).thenReturn(group);
        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.of(group));

        GroupExistsException exception = assertThrows(GroupExistsException.class,
                () -> groupServiceImpl.save(groupDTO));

        assertEquals("Group with " + groupName + " already exists.", exception.getMessage());

        verify(mockGroupRepository).findByName(groupName);
        verify(mockGroupRepository, never()).save(group);
    }

    @Test
    void findByIdAsDTO_ShouldReturnGroupDTO_WhenGroupExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(mockGroupDTOConverter.toGroupDTO(group)).thenReturn(groupDTO);

        GroupDTO result = groupServiceImpl.findByIdAsDTO(groupId);

        assertNotNull(result);
        assertEquals(group.getName(), result.getName());

        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupDTOConverter).toGroupDTO(group);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenGroupDoesNotExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> groupServiceImpl.findByIdAsDTO(groupId));

        assertEquals("Group with ID " + groupId + " not found.", exception.getMessage());

        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupDTOConverter, never()).toGroupDTO(group);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfGroup_WhenGroupExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Group> groups = List.of(group);
        Page<Group> expectedPage = new PageImpl<>(groups, pageable, groups.size());

        when(mockGroupRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockGroupDTOConverter.toGroupDTO(group)).thenReturn(groupDTO);

        Page<GroupDTO> recivedPage = groupServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getName(), recivedPage.getContent().get(0).getName());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeletedGroup_WhenGroupExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.of(group));

        groupServiceImpl.deleteById(groupId);

        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupRepository).deleteById(groupId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenGroupDoesNotExists() {
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> groupServiceImpl.deleteById(groupId));

        assertEquals("Group with ID " + groupId + " not found.", exception.getMessage());
        verify(mockGroupRepository).findById(groupId);
        verify(mockGroupRepository, never()).deleteById(groupId);
    }
}