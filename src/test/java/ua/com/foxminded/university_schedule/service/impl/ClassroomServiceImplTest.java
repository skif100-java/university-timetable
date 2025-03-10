package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.com.foxminded.university_schedule.convert.ClassroomDTOConverter;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.repository.ClassroomRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassroomServiceImplTest {

    @Mock
    private ClassroomRepository mockClassroomRepository;

    @Mock
    private ClassroomDTOConverter mockClassroomDTOConverter;

    @InjectMocks
    private ClassroomServiceImpl classroomServiceImpl;

    private ClassroomDTO classroomDTO;
    private Classroom classroom;
    private final String classroomName = "K709";

    @BeforeEach
    void setUp() {
        classroomDTO = new ClassroomDTO();
        classroomDTO.setName(classroomName);

        classroom = new Classroom();
        classroom.setName(classroomName);
    }

    @Test
    void save_ShouldSaveClassroom_WhenClassroomDoesNotExist() {

        when(mockClassroomDTOConverter.toClassroom(classroomDTO)).thenReturn(classroom);
        when(mockClassroomRepository.findByName(classroom.getName())).thenReturn(Optional.empty());

        classroomServiceImpl.save(classroomDTO);

        verify(mockClassroomRepository).save(classroom);
        verify(mockClassroomRepository).findByName(classroomName);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenClassroomExists() {
        when(mockClassroomDTOConverter.toClassroom(classroomDTO)).thenReturn(classroom);
        when(mockClassroomRepository.findByName(classroom.getName())).thenReturn(Optional.of(classroom));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
                () -> classroomServiceImpl.save(classroomDTO));

        assertEquals("Classroom with " + classroomName + " already exists.", exception.getMessage());
        verify(mockClassroomRepository, never()).save(classroom);
    }

    @Test
    void findAllAsDTO() {
    }

//    @Test
//    void findByIdAsDTO() {
//    }
//
//    @Test
//    void deleteById() {
//    }
}