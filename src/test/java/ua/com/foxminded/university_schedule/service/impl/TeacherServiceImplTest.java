package ua.com.foxminded.university_schedule.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.com.foxminded.university_schedule.convert.TeacherDTOConverter;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.dto.TeacherRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.DuplicateTeacherException;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceImplTest {

    @Mock
    private TeacherRepository mockTeacherRepository;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private TeacherDTOConverter mockTeacherDTOConverter;

    @InjectMocks
    private TeacherServiceImpl teacherServiceImpl;

    private Teacher teacher;
    private TeacherDTO teacherDTO;
    private final int teacherId = 45;
    private final String firstName = "Kell";
    private final String lastName = "Boil";
    private final String teacherEmail = "kellboil@exampel.com";
    private final String degree = "Professor";
    private final Role role = Role.valueOf("TEACHER");

    @BeforeEach
    void setUp() {
        teacher = new Teacher();
        teacher.setId(teacherId);
        teacher.setFirstName(firstName);
        teacher.setLastName(lastName);
        teacher.setEmail(teacherEmail);
        teacher.setDegree(degree);
        teacher.setRole(role);

        teacherDTO = TeacherDTO.builder()
                .email(teacherEmail)
                .build();
    }

    @Test
    void save_ShouldSavedTeacher_WhenTeacherDoesNotExistsIntoDatabase() {
        when(mockTeacherDTOConverter.toTeacher(teacherDTO)).thenReturn(teacher);
        when(mockTeacherRepository.findByEmail(teacherEmail)).thenReturn(Optional.empty());

        teacherServiceImpl.save(teacherDTO);

        verify(mockTeacherDTOConverter).toTeacher(teacherDTO);
        verify(mockTeacherRepository).findByEmail(teacherEmail);
        verify(mockTeacherRepository).save(teacher);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenTeacherExistsIntoDatabase() {
        when(mockTeacherDTOConverter.toTeacher(teacherDTO)).thenReturn(teacher);
        when(mockTeacherRepository.findByEmail(teacherEmail)).thenReturn(Optional.of(teacher));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
                () -> teacherServiceImpl.save(teacherDTO));

        assertEquals("Teacher with " + teacherEmail + " already exists.", exception.getMessage());

        verify(mockTeacherRepository).findByEmail(teacherEmail);
        verify(mockTeacherRepository, never()).save(teacher);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfTeacher_WhenTeachersExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Teacher> teachers = List.of(teacher);
        Page<Teacher> expectedPage = new PageImpl<>(teachers, pageable, teachers.size());

        when(mockTeacherRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockTeacherDTOConverter.toTeacherDTO(teacher)).thenReturn(teacherDTO);

        Page<TeacherDTO> recivedPage = teacherServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getEmail(), recivedPage.getContent().get(0).getEmail());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void findByIdAsDTO_ShouldReturnTeacherDTO_WhenTeacherExists() {
        when(mockTeacherRepository.findById(teacherId)).thenReturn(Optional.of(teacher));
        when(mockTeacherDTOConverter.toTeacherDTO(teacher)).thenReturn(teacherDTO);

        TeacherDTO result = teacherServiceImpl.findByIdAsDTO(teacherId);

        assertNotNull(result);
        assertEquals(teacher.getEmail(), result.getEmail());

        verify(mockTeacherRepository).findById(teacherId);
        verify(mockTeacherDTOConverter).toTeacherDTO(teacher);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenTeacherDoesNotExists() {
        when(mockTeacherRepository.findById(teacherId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> teacherServiceImpl.findByIdAsDTO(teacherId));

        assertEquals("Teacher with ID " + teacherId + " not found.", exception.getMessage());

        verify(mockTeacherRepository).findById(teacherId);
        verify(mockTeacherDTOConverter, never()).toTeacherDTO(teacher);
    }

    @Test
    void findByEmail_ShouldReturnTeacher_WhenEmailIsExists() {
        when(mockTeacherRepository.findByEmail(teacherEmail)).thenReturn(Optional.of(teacher));
        
        Teacher recivedTeacher = teacherServiceImpl.findByEmail(teacherEmail);

        assertNotNull(recivedTeacher);
        assertEquals(teacher.getEmail(), recivedTeacher.getEmail());
        verify(mockTeacherRepository).findByEmail(teacherEmail);
    }

    @Test
    void findByEmail_ShouldThrowEntityAlreadyExistsException_WhenEmailDoesNotExists() {
        when(mockTeacherRepository.findByEmail(teacherEmail)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> teacherServiceImpl.findByEmail(teacherEmail));

        assertEquals("Teacher with " + teacherEmail + " not found.", exception.getMessage());
        verify(mockTeacherRepository, times(1)).findByEmail(teacherEmail);

    }

    @Test
    void update_ShouldGerUpdatedTeacher_WhenIdIsExists() {

        TeacherDTO expectedTeacher = new TeacherDTO();
        expectedTeacher.setId(45);
        expectedTeacher.setFirstName("Kell");
        expectedTeacher.setLastName("Boil");
        expectedTeacher.setEmail("kellboil@exampel.com");
        expectedTeacher.setDegree("Doctor of Science");
        expectedTeacher.setRole("TEACHER");


        when(mockTeacherRepository.findById(teacherId)).thenReturn(Optional.of(teacher));
        teacherServiceImpl.update(expectedTeacher);

        ArgumentCaptor<Teacher> teacherCaptor = ArgumentCaptor.forClass(Teacher.class);
        verify(mockTeacherRepository).save(teacherCaptor.capture());
        Teacher savedTeacher = teacherCaptor.getValue();

        assertEquals(expectedTeacher.getId(), savedTeacher.getId());
        assertEquals(expectedTeacher.getFirstName(), savedTeacher.getFirstName());
        assertEquals(expectedTeacher.getLastName(), savedTeacher.getLastName());
        assertEquals(expectedTeacher.getEmail(), savedTeacher.getEmail());
        assertEquals(expectedTeacher.getDegree(), savedTeacher.getDegree());
        assertEquals(Role.valueOf(expectedTeacher.getRole()), savedTeacher.getRole());

        verify(mockTeacherRepository).findById(teacherId);
        verify(mockTeacherRepository).save(teacher);
    }

    @Test
    void update_ShouldGerNotUpdatedTeacher_WhenIdNotExists() {
        TeacherDTO expectedTeacher = new TeacherDTO();
        expectedTeacher.setId(45);
        expectedTeacher.setFirstName("Kell");
        expectedTeacher.setLastName("Boil");
        expectedTeacher.setEmail("kellboil@exampel.com");
        expectedTeacher.setDegree("Doctor of Science");
        expectedTeacher.setRole("TEACHER");

        when(mockTeacherRepository.findById(expectedTeacher.getId())).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> teacherServiceImpl.update(expectedTeacher));

        assertEquals("Teacher with ID 45 not found.", exception.getMessage());

        verify(mockTeacherRepository, never()).save(teacher);
    }

    @Test
    void saveNewTeacher_ShouldSavedNewTeacher_WhenMailNotExists() {
        TeacherRegisterDTO newTeacher = new TeacherRegisterDTO();
        newTeacher.setFirstName("Kell");
        newTeacher.setLastName("Boil");
        newTeacher.setEmail("kellboil@exampel.com");
        newTeacher.setDegree("Doctor of Science");
        newTeacher.setRole("TEACHER");
        newTeacher.setPassword("1234");
        newTeacher.setConfirmPassword("1234");

        when(personRepository.findByEmail(newTeacher.getEmail())).thenReturn(Optional.empty());
        when(encoder.encode(newTeacher.getPassword())).thenReturn("encoderPassword");

        teacherServiceImpl.saveNewTeacher(newTeacher);

        ArgumentCaptor<Teacher> teacherCaptor = ArgumentCaptor.forClass(Teacher.class);
        verify(mockTeacherRepository).save(teacherCaptor.capture());
        Teacher savedTeacher = teacherCaptor.getValue();

        assertEquals(newTeacher.getFirstName(), savedTeacher.getFirstName());
        assertEquals(newTeacher.getLastName(), savedTeacher.getLastName());
        assertEquals(newTeacher.getEmail(), savedTeacher.getEmail());
        assertEquals(newTeacher.getDegree(), savedTeacher.getDegree());
        assertEquals(Role.valueOf(newTeacher.getRole()), savedTeacher.getRole());
        assertEquals("encoderPassword", savedTeacher.getPassword());
    }

    @Test
    void saveNewTeacher_ShouldNotSavedNewTeacher_WhenMailExists() {
        TeacherRegisterDTO newTeacher = new TeacherRegisterDTO();
        newTeacher.setFirstName("Kell");
        newTeacher.setLastName("Boil");
        newTeacher.setEmail("kellboil@exampel.com");
        newTeacher.setDegree("Doctor of Science");
        newTeacher.setRole("TEACHER");
        newTeacher.setPassword("1234");
        newTeacher.setConfirmPassword("1234");

        when(personRepository.findByEmail(newTeacher.getEmail())).thenReturn(Optional.of(teacher));

        DuplicateTeacherException exception = assertThrows(DuplicateTeacherException.class,
                () -> teacherServiceImpl.saveNewTeacher(newTeacher));

        assertEquals("Teacher with kellboil@exampel.com already exists.", exception.getMessage());
        verify(mockTeacherRepository, never()).save(teacher);
    }
}