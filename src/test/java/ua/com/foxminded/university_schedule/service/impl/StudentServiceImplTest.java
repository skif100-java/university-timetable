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
import ua.com.foxminded.university_schedule.convert.StudentDTOConverter;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.dto.StudentRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.DuplicateStudentException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository mockStudentRepository;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private StudentDTOConverter mockStudentDTOConverter;

    @Mock
    private GroupRepository mockGroupRepository;

    @Mock
    private PasswordEncoder encoder;

    @InjectMocks
    private StudentServiceImpl studentServiceImpl;

    private Student student;
    private StudentDTO studentDTO;
    private Group group;
    private GroupDTO groupDTO;
    private final int studentId = 98;
    private final String studentEmail = "stivdarton@example.com";
    private final String groupName = "DF-34";

    @BeforeEach
    void setUp() {
        group = new Group();
        group.setName(groupName);

        groupDTO = new GroupDTO();
        groupDTO.setName(groupName);

        student = new Student();
        student.setId(studentId);
        student.setEmail(studentEmail);
        student.setGroup(group);

        studentDTO = StudentDTO.builder()
                .email(studentEmail)
                .groupDTO(groupDTO)
                .build();
    }

    @Test
    void save_ShouldSavedStudent_WhenStudentExistsIntoDatabase() {
        when(mockStudentDTOConverter.toStudent(studentDTO)).thenReturn(student);
        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.of(student));

        studentServiceImpl.save(studentDTO);

        verify(mockStudentDTOConverter).toStudent(studentDTO);
        verify(mockStudentRepository).findById(studentId);
        verify(mockStudentRepository).save(student);
    }

    @Test
    void save_ShouldThrowEntityNotFoundException_WhenStudentNotExistsIntoDatabase() {
        when(mockStudentDTOConverter.toStudent(studentDTO)).thenReturn(student);
        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> studentServiceImpl.save(studentDTO));

        assertEquals("Student with ID 98 not found.", exception.getMessage());

        verify(mockStudentRepository).findById(studentId);
        verify(mockStudentRepository, never()).save(student);
    }

    @Test
    void findByIdAsDTO_ShouldReturnStudentDTO_WhenStudentExists() {
        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(mockStudentDTOConverter.toStudentDTO(student)).thenReturn(studentDTO);

        StudentDTO result = studentServiceImpl.findByIdAsDTO(studentId);

        assertNotNull(result);
        assertEquals(student.getEmail(), result.getEmail());

        verify(mockStudentRepository).findById(studentId);
        verify(mockStudentDTOConverter).toStudentDTO(student);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenStudentDoesNotExists() {
        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> studentServiceImpl.findByIdAsDTO(studentId));

        assertEquals("Student with ID " + studentId + " not found.", exception.getMessage());

        verify(mockStudentRepository).findById(studentId);
        verify(mockStudentDTOConverter, never()).toStudentDTO(student);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfStudent_WhenStudentsExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Student> students = List.of(student);
        Page<Student> expectedPage = new PageImpl<>(students, pageable, students.size());

        when(mockStudentRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockStudentDTOConverter.toStudentDTO(student)).thenReturn(studentDTO);

        Page<StudentDTO> recivedPage = studentServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getEmail(), recivedPage.getContent().get(0).getEmail());
        assertEquals(expectedPage.getContent().get(0).getGroup().getName(), recivedPage.getContent().get(0).getGroupDTO().getName());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeletedStudent_WhenStudentExists() {
        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.of(student));

        studentServiceImpl.deleteById(studentId);

        verify(mockStudentRepository).findById(studentId);
        verify(mockStudentRepository).deleteById(studentId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenStudentDoesNotExists() {
        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> studentServiceImpl.deleteById(studentId));

        assertEquals("Student with ID " + studentId + " not found.", exception.getMessage());
        verify(mockStudentRepository).findById(studentId);
        verify(mockStudentRepository, never()).deleteById(studentId);
    }

    @Test
    void findByGroupName_ShouldReturnListStudents_WhenGroupExists() {
        List<Student> expectedStudents = List.of(student);

        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.of(group));
        when(mockStudentRepository.findByGroupName(groupName)).thenReturn(List.of(student));

        List<Student> receivedStudents = studentServiceImpl.findByGroupName(groupName);

        assertNotNull(receivedStudents);
        assertEquals(expectedStudents.get(0).getEmail(), receivedStudents.get(0).getEmail());
        assertEquals(expectedStudents.get(0).getGroup().getName(), receivedStudents.get(0).getGroup().getName());

        verify(mockGroupRepository).findByName(groupName);
        verify(mockStudentRepository).findByGroupName(groupName);

    }

    @Test
    void findByGroupName_ShouldThrowEntityNotFoundException_WhenGroupDoesNotExists() {
        when(mockGroupRepository.findByName(groupName)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> studentServiceImpl.findByGroupName(groupName));

        assertEquals("Group with " + groupName + " not found.", exception.getMessage());
        verify(mockStudentRepository, never()).findByGroupName(groupName);
    }

    @Test
    void saveNewStudent_ShouldSavedNewStudent_WhenAllValueCorrect() {
        StudentRegisterDTO expectedUser = new StudentRegisterDTO();
        expectedUser.setFirstName("Kolin");
        expectedUser.setLastName("Farel");
        expectedUser.setEmail("kolinfarel@mail.com");
        expectedUser.setRole("STUDENT");
        expectedUser.setPassword("1234");
        expectedUser.setConfirmPassword("1234");
        expectedUser.setGroupId(6);

        when(personRepository.findByEmail(expectedUser.getEmail())).thenReturn(Optional.empty());
        when(mockGroupRepository.findById(expectedUser.getGroupId())).thenReturn(Optional.of(group));
        when(encoder.encode("1234")).thenReturn("encoderPassword");
        studentServiceImpl.saveNewStudent(expectedUser);


        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(mockStudentRepository).save(studentCaptor.capture());
        Student savedStudent = studentCaptor.getValue();

        assertEquals(expectedUser.getFirstName(), savedStudent.getFirstName());
        assertEquals(expectedUser.getLastName(), savedStudent.getLastName());
        assertEquals(expectedUser.getEmail(), savedStudent.getEmail());
        assertEquals(expectedUser.getRole(), String.valueOf(savedStudent.getRole()));
        assertEquals("encoderPassword", savedStudent.getPassword());
    }

    @Test
    void saveNewStudent_ShouldSavedGetDuplicatedUser_WhenMailIsExists() {

        StudentRegisterDTO expectedUser = new StudentRegisterDTO();
        expectedUser.setFirstName("Kolin");
        expectedUser.setLastName("Farel");
        expectedUser.setEmail("kolinfarel@mail.com");
        expectedUser.setRole("STUDENT");
        expectedUser.setPassword("1234");
        expectedUser.setConfirmPassword("1234");
        expectedUser.setGroupId(6);

        when(personRepository.findByEmail(expectedUser.getEmail())).thenReturn(Optional.of(student));
        DuplicateStudentException exception = assertThrows(DuplicateStudentException.class,
                () -> studentServiceImpl.saveNewStudent(expectedUser));

        assertEquals("Student with kolinfarel@mail.com already exists.", exception.getMessage());
        verify(mockStudentRepository, never()).save(student);
    }

    @Test
    void changeGroupStudent_ShouldGerChangedStudentGroup_WhenGroupExists() {
        int studentId = 98;
        Group group = new Group();
        group.setId(3);
        group.setName("WW-21");

        when(mockStudentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(mockGroupRepository.findById(group.getId())).thenReturn(Optional.of(group));
        studentServiceImpl.changeGroupStudent(studentId, group.getId());

        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(mockStudentRepository).save(studentCaptor.capture());
        Student savedStudent = studentCaptor.getValue();

        assertEquals(student.getFirstName(), savedStudent.getFirstName());
        assertEquals(student.getLastName(), savedStudent.getLastName());
        assertEquals(student.getRole(), savedStudent.getRole());
        assertEquals(student.getGroup().getId(), savedStudent.getGroup().getId());
        assertEquals(student.getGroup().getName(), savedStudent.getGroup().getName());

        verify(mockStudentRepository).save(student);
    }

    @Test
    void changeGroupStudent_ShouldGeEntityException_WhenGroupNotExists() {
        int studentId1 = 98;
        int groupId = 2;
        when(mockStudentRepository.findById(studentId1)).thenReturn(Optional.of(student));
        when(mockGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> studentServiceImpl.changeGroupStudent(studentId1, groupId));
        assertEquals("Group with ID 2 not found.", exception.getMessage());
        verify(mockStudentRepository, never()).save(student);
    }
}