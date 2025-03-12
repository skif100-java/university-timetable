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
import ua.com.foxminded.university_schedule.convert.TeacherDTOConverter;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Teacher;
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
    private TeacherDTOConverter mockTeacherDTOConverter;

    @InjectMocks
    private TeacherServiceImpl teacherServiceImpl;

    private Teacher teacher;
    private TeacherDTO teacherDTO;
    private final int teacherId = 45;
    private final String teacherEmail = "tomsanders@exampel.com";

    @BeforeEach
    void setUp() {
        teacher = new Teacher();
        teacher.setId(teacherId);
        teacher.setEmail(teacherEmail);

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
}