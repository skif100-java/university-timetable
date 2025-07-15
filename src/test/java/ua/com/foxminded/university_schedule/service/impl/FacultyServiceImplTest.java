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
import ua.com.foxminded.university_schedule.convert.FacultyDTOConverter;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.dto.form.FacultyDtoForm;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.FacultyExistsException;
import ua.com.foxminded.university_schedule.model.Faculty;
import ua.com.foxminded.university_schedule.repository.FacultyRepository;
import ua.com.foxminded.university_schedule.repository.GroupRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacultyServiceImplTest {

    @Mock
    private FacultyRepository mockFacultyRepository;


    @Mock
    private GroupRepository groupRepository;

    @Mock
    private FacultyDTOConverter mockFacultyDTOConverter;

    @InjectMocks
    private FacultyServiceImpl facultyServiceImpl;

    private Faculty faculty;
    private FacultyDTO facultyDTO;
    private FacultyDtoForm facultyDtoForm;

    private final int facultyId = 32;
    private final String facultyName = "Mathematics";

    @BeforeEach
    void setUp() {
        faculty = new Faculty();
        faculty.setId(facultyId);
        faculty.setName(facultyName);

        facultyDTO = new FacultyDTO();
        facultyDTO.setName(facultyName);

        facultyDtoForm = new FacultyDtoForm();
        facultyDtoForm.setId(facultyId);
        facultyDtoForm.setName(facultyName);
    }

    @Test
    void save_ShouldSavedFaculty_WhenFacultyDoesNotExistsIntoDatabase() {
        when(mockFacultyDTOConverter.toFaculty(facultyDTO)).thenReturn(faculty);
        when(mockFacultyRepository.findByName(facultyName)).thenReturn(Optional.empty());

        facultyServiceImpl.save(facultyDTO);

        verify(mockFacultyDTOConverter).toFaculty(facultyDTO);
        verify(mockFacultyRepository).findByName(facultyName);
        verify(mockFacultyRepository).save(faculty);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenFacultyExistsIntoDatabase() {
        when(mockFacultyDTOConverter.toFaculty(facultyDTO)).thenReturn(faculty);
        when(mockFacultyRepository.findByName(facultyName)).thenReturn(Optional.of(faculty));

        FacultyExistsException exception = assertThrows(FacultyExistsException.class,
                () -> facultyServiceImpl.save(facultyDTO));

        assertEquals("Faculty with " + facultyName + " already exists.", exception.getMessage());

        verify(mockFacultyRepository).findByName(facultyName);
        verify(mockFacultyRepository, never()).save(faculty);
    }

    @Test
    void findByIdAsDTO_ShouldReturnFacultyDTO_WhenFacultyExists() {
        when(mockFacultyRepository.findById(facultyId)).thenReturn(Optional.of(faculty));
        when(mockFacultyDTOConverter.toFacultyDTO(faculty)).thenReturn(facultyDTO);

        FacultyDTO result = facultyServiceImpl.findByIdAsDTO(facultyId);

        assertNotNull(result);
        assertEquals(faculty.getName(), result.getName());

        verify(mockFacultyRepository).findById(facultyId);
        verify(mockFacultyDTOConverter).toFacultyDTO(faculty);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenFacultyDoesNotExists() {
        when(mockFacultyRepository.findById(facultyId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> facultyServiceImpl.findByIdAsDTO(facultyId));

        assertEquals("Faculty with ID " + facultyId + " not found.", exception.getMessage());

        verify(mockFacultyRepository).findById(facultyId);
        verify(mockFacultyDTOConverter, never()).toFacultyDTO(faculty);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfFaculty_WhenFacultyExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Faculty> faculties = List.of(faculty);
        Page<Faculty> expectedPage = new PageImpl<>(faculties, pageable, faculties.size());

        when(mockFacultyRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockFacultyDTOConverter.toFacultyDTO(faculty)).thenReturn(facultyDTO);

        Page<FacultyDTO> recivedPage = facultyServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getName(), recivedPage.getContent().get(0).getName());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeletedFaculty_WhenFacultyExists() {
        when(mockFacultyRepository.findById(facultyId)).thenReturn(Optional.of(faculty));

        facultyServiceImpl.deleteById(facultyId);

        verify(mockFacultyRepository).findById(facultyId);
        verify(mockFacultyRepository).deleteById(facultyId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenFacultyDoesNotExists() {
        when(mockFacultyRepository.findById(facultyId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> facultyServiceImpl.deleteById(facultyId));

        assertEquals("Faculty with ID " + facultyId + " not found.", exception.getMessage());
        verify(mockFacultyRepository).findById(facultyId);
        verify(mockFacultyRepository, never()).deleteById(facultyId);
    }

    @Test
    void update_ShouldGetUpdateProfile_WhenIdIsExists() {
        when(mockFacultyRepository.findById(facultyId)).thenReturn(Optional.of(faculty));
        facultyServiceImpl.update(facultyDtoForm);
        verify(mockFacultyRepository).findById(facultyId);
        verify(mockFacultyRepository).save(faculty);
    }

    @Test
    void update_ShouldGetExceptionNotFound_WhenIdNotExists() {
        when(mockFacultyRepository.findById(facultyId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> facultyServiceImpl.update(facultyDtoForm));
        assertEquals("Faculty with ID 32 not found.", exception.getMessage());
        verify(mockFacultyRepository, never()).save(faculty);
    }

    @Test
    void saveNewFaculty_ShouldGetSavedNewFaculty_WhenIdIsNotExists() {
        Faculty savedFaculty = new Faculty();
        savedFaculty.setName("Physics");

        FacultyDtoForm newFaculty = new FacultyDtoForm();
        newFaculty.setName("Physics");
        when(mockFacultyRepository.findByName(newFaculty.getName())).thenReturn(Optional.empty());
        facultyServiceImpl.saveNewFaculty(newFaculty);
        verify(mockFacultyRepository).findByName(newFaculty.getName());
        verify(mockFacultyRepository).save(savedFaculty);
    }

    @Test
    void saveNewFaculty_ShouldGetExceptionEntityExists_WhenIdExists() {
        when(mockFacultyRepository.findByName(facultyName)).thenReturn(Optional.of(faculty));

        FacultyExistsException exception = assertThrows(FacultyExistsException.class,
                () -> facultyServiceImpl.saveNewFaculty(facultyDtoForm));
        assertEquals("Faculty with Mathematics already exists.", exception.getMessage());
        verify(mockFacultyRepository, never()).save(faculty);
    }
}