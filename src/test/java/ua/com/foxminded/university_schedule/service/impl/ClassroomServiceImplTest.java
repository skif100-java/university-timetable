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
import ua.com.foxminded.university_schedule.convert.ClassroomDTOConverter;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.dto.form.ClassroomDtoForm;
import ua.com.foxminded.university_schedule.exeption.DuplicateClassroomException;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Classroom;
import ua.com.foxminded.university_schedule.repository.ClassroomRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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
    private ClassroomDtoForm classroomDtoForm;
    private final int classroomId = 43;
    private final String classroomName = "K709";
    private final int classroomFloor = 4;

    @BeforeEach
    void setUp() {
        classroomDTO = new ClassroomDTO();
        classroomDTO.setName(classroomName);

        classroom = new Classroom();
        classroom.setName(classroomName);
        classroom.setId(classroomId);

        classroomDtoForm = new ClassroomDtoForm();
        classroomDtoForm.setId(classroomId);
        classroomDtoForm.setName(classroomName);
        classroomDtoForm.setFloor(classroomFloor);
    }

    @Test
    void save_ShouldSavedClassroom_WhenClassroomDoesNotExistIntoDatabase() {
        when(mockClassroomDTOConverter.toClassroom(classroomDTO)).thenReturn(classroom);
        when(mockClassroomRepository.findByName(classroom.getName())).thenReturn(Optional.empty());

        classroomServiceImpl.save(classroomDTO);

        verify(mockClassroomRepository).findByName(classroomName);
        verify(mockClassroomRepository).save(classroom);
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
    void findAllAsDTO_ShouldReturnPageOfClassroom_WhenClassroomExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Classroom> classrooms = List.of(classroom);
        Page<Classroom> expectedPage = new PageImpl<>(classrooms, pageable, classrooms.size());

        when(mockClassroomRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockClassroomDTOConverter.toClassroomDTO(classroom)).thenReturn(classroomDTO);

        Page<ClassroomDTO> recivedPage = classroomServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(1, recivedPage.getTotalElements());
        assertEquals(classroomDTO, recivedPage.getContent().get(0));
        verify(mockClassroomRepository).findAll(pageable);
        verify(mockClassroomDTOConverter).toClassroomDTO(classroom);
    }

    @Test
    void findByIdAsDTO_ShouldReturnClassroomDTO_WhenClassroomExists() {
        when(mockClassroomRepository.findById(classroomId)).thenReturn(Optional.of(classroom));
        when(mockClassroomDTOConverter.toClassroomDTO(classroom)).thenReturn(classroomDTO);

        ClassroomDTO result = classroomServiceImpl.findByIdAsDTO(classroomId);

        assertNotNull(result);
        assertEquals(classroomDTO, result);
        verify(mockClassroomRepository).findById(classroomId);
        verify(mockClassroomDTOConverter).toClassroomDTO(classroom);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenClassroomDoesNotExists() {
        when(mockClassroomRepository.findById(classroomId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> classroomServiceImpl.findByIdAsDTO(classroomId));
        assertEquals("Classroom with ID " + classroomId + " not found.", exception.getMessage());
        verify(mockClassroomRepository).findById(classroomId);
        verify(mockClassroomDTOConverter, never()).toClassroomDTO(classroom);
    }

    @Test
    void deleteById_ShouldDeleteClassroom_WhenClassroomExists() {
        when(mockClassroomRepository.findById(classroomId)).thenReturn(Optional.of(classroom));

        classroomServiceImpl.deleteById(classroomId);

        verify(mockClassroomRepository).findById(classroomId);
        verify(mockClassroomRepository).deleteById(classroomId);
    }

    @Test
    void deleteById_ShouldNotDeleteClassroom_WhenClassroomDoesNotExists() {
        when(mockClassroomRepository.findById(classroomId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> classroomServiceImpl.deleteById(classroomId));

        assertEquals("Classroom with ID " + classroomId + " not found.", exception.getMessage());
        verify(mockClassroomRepository).findById(classroomId);
        verify(mockClassroomRepository, never()).deleteById(classroomId);
    }

    @Test
    void update_ShouldGetUpdateProfile_WhenIdIsExists() {
        when(mockClassroomRepository.findById(classroomId)).thenReturn(Optional.of(classroom));
        classroomServiceImpl.update(classroomDtoForm);
        verify(mockClassroomRepository).findById(classroomId);
        verify(mockClassroomRepository).save(classroom);
    }

    @Test
    void update_ShouldGetExceptionNotFound_WhenIdNotExists() {
        when(mockClassroomRepository.findById(classroomId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> classroomServiceImpl.update(classroomDtoForm));
        assertEquals("Classroom with ID 43 not found.", exception.getMessage());
        verify(mockClassroomRepository, never()).save(classroom);
    }

    @Test
    void saveNewClassroom_ShouldGetSavedNewClassroom_WhenIdIsNotExists() {
        Classroom savedClassroom = new Classroom();
        savedClassroom.setName("N123");
        savedClassroom.setFloor(2);

        ClassroomDtoForm newClassroom = new ClassroomDtoForm();
        newClassroom.setName("N123");
        newClassroom.setFloor(2);
        when(mockClassroomRepository.findByName(newClassroom.getName())).thenReturn(Optional.empty());
        classroomServiceImpl.saveNewClassroom(newClassroom);
        verify(mockClassroomRepository).findByName(newClassroom.getName());
        verify(mockClassroomRepository).save(savedClassroom);
    }

    @Test
    void saveNewClassroom_ShouldGetExceptionEntityExists_WhenIdExists() {
        when(mockClassroomRepository.findByName(classroomName)).thenReturn(Optional.of(classroom));

        DuplicateClassroomException exception = assertThrows(DuplicateClassroomException.class,
                () -> classroomServiceImpl.saveNewClassroom(classroomDtoForm));
        assertEquals("Classroom with K709 already exists.", exception.getMessage());
        verify(mockClassroomRepository, never()).save(classroom);
    }
}