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
import ua.com.foxminded.university_schedule.convert.StudentDTOConverter;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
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
    private StudentDTOConverter mockStudentDTOConverter;

    @Mock
    private GroupRepository mockGroupRepository;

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
    void save_ShouldSavedStudent_WhenStudentDoesNotExistsIntoDatabase() {
        when(mockStudentDTOConverter.toStudent(studentDTO)).thenReturn(student);
        when(mockStudentRepository.findByEmail(studentEmail)).thenReturn(Optional.empty());

        studentServiceImpl.save(studentDTO);

        verify(mockStudentDTOConverter).toStudent(studentDTO);
        verify(mockStudentRepository).findByEmail(studentEmail);
        verify(mockStudentRepository).save(student);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenStudentExistsIntoDatabase() {
        when(mockStudentDTOConverter.toStudent(studentDTO)).thenReturn(student);
        when(mockStudentRepository.findByEmail(studentEmail)).thenReturn(Optional.of(student));

        EntityAlreadyExistsException exception = assertThrows(EntityAlreadyExistsException.class,
                () -> studentServiceImpl.save(studentDTO));

        assertEquals("Student with " + studentEmail + " already exists.", exception.getMessage());

        verify(mockStudentRepository).findByEmail(studentEmail);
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
    void deleteById_ShouldGetDeletedStudent_WhenStudentIsExists() {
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
}