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
import ua.com.foxminded.university_schedule.convert.LessonsDTOConverter;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.LessonExistsException;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.model.enums.LessonType;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceImplTest {

    @Mock
    private LessonRepository mockLessonRepository;

    @Mock
    private LessonsDTOConverter mockLessonsDTOConverter;

    @Mock
    private TeacherRepository mockTeacherRepository;

    @InjectMocks
    private LessonServiceImpl lessonServiceImpl;

    private Lesson lesson;
    private LessonDTO lessonDTO;
    private Teacher teacher;
    private PersonDTO personDTO;
    private LocalDateTime startTime;
    private final String teacherEmail = "jonsmith@example.com";
    private final int lessonId = 56;

    @BeforeEach
    void setUp() {
        teacher = new Teacher();
        teacher.setEmail(teacherEmail);

        startTime = LocalDateTime.now();

        lesson = new Lesson();
        lesson.setId(lessonId);
        lesson.setStartTime(startTime);
        lesson.setTeacher(teacher);

        personDTO = new PersonDTO();
        personDTO.setEmail(teacherEmail);

        lessonDTO = new LessonDTO();
        lessonDTO.setId(lessonId);
        lessonDTO.setStartTime(startTime);
        lessonDTO.setPersonDTO(personDTO);
    }

    @Test
    void save_ShouldSavedLesson_WhenLessonDoesNotExistsIntoDatabase() {
        teacher.setId(2);
        when(mockLessonsDTOConverter.toLesson(lessonDTO)).thenReturn(lesson);
        when(mockTeacherRepository.findById(teacher.getId())).thenReturn(Optional.of(teacher));
        when(mockLessonRepository.findByTeacherAndStartTime(teacher, startTime)).thenReturn(Optional.empty());

        lessonServiceImpl.save(lessonDTO);

        verify(mockLessonsDTOConverter).toLesson(lessonDTO);
        verify(mockTeacherRepository).findById(teacher.getId());
        verify(mockLessonRepository).findByTeacherAndStartTime(teacher, startTime);
        verify(mockLessonRepository).save(lesson);
    }

    @Test
    void save_ShouldThrowEntityAlreadyExistsException_WhenLessonWithSameTeacherAndTimeExists() {
        teacher.setId(2);
        when(mockLessonsDTOConverter.toLesson(lessonDTO)).thenReturn(lesson);
        when(mockTeacherRepository.findById(teacher.getId())).thenReturn(Optional.of(teacher));
        when(mockLessonRepository.findByTeacherAndStartTime(teacher, startTime)).thenReturn(Optional.of(lesson));

        LessonExistsException exception = assertThrows(LessonExistsException.class,
                () -> lessonServiceImpl.save(lessonDTO));

        assertEquals("Lesson with " + "Teacher and Start time"  + " already exists.", exception.getMessage());
        verify(mockLessonsDTOConverter).toLesson(lessonDTO);
        verify(mockTeacherRepository).findById(teacher.getId());
        verify(mockLessonRepository).findByTeacherAndStartTime(teacher, startTime);
        verify(mockLessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void findByIdAsDTO_ShouldReturnLessonDTO_WhenLessonExists() {
        when(mockLessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(mockLessonsDTOConverter.toLessonDTO(lesson)).thenReturn(lessonDTO);

        LessonDTO result = lessonServiceImpl.findByIdAsDTO(lessonId);

        assertNotNull(result);
        assertEquals(lesson.getId(), result.getId());
        assertEquals(lesson.getStartTime(), result.getStartTime());
        assertEquals(lesson.getTeacher().getEmail(), result.getPersonDTO().getEmail());

        verify(mockLessonRepository).findById(lessonId);
        verify(mockLessonsDTOConverter).toLessonDTO(lesson);
    }

    @Test
    void findByIdAsDTO_ShouldThrowEntityNotFoundException_WhenLessonDoesNotExists() {
        when(mockLessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonServiceImpl.findByIdAsDTO(lessonId));

        assertEquals("Lesson with ID " + lessonId + " not found.", exception.getMessage());

        verify(mockLessonRepository).findById(lessonId);
        verify(mockLessonsDTOConverter, never()).toLessonDTO(lesson);
    }

    @Test
    void findAllAsDTO_ShouldReturnPageOfLesson_WhenLessonsExists() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Lesson> lessons = List.of(lesson);
        Page<Lesson> expectedPage = new PageImpl<>(lessons, pageable, lessons.size());

        when(mockLessonRepository.findAll(pageable)).thenReturn(expectedPage);
        when(mockLessonsDTOConverter.toLessonDTO(lesson)).thenReturn(lessonDTO);

        Page<LessonDTO> recivedPage = lessonServiceImpl.findAllAsDTO(pageable);

        assertNotNull(recivedPage);
        assertEquals(expectedPage.getContent().get(0).getId(), recivedPage.getContent().get(0).getId());
        assertEquals(expectedPage.getContent().get(0).getStartTime(), recivedPage.getContent().get(0).getStartTime());
        assertEquals(expectedPage.getContent().get(0).getTeacher().getEmail(), recivedPage.getContent().get(0).getPersonDTO().getEmail());
        assertEquals(expectedPage.getTotalPages(), recivedPage.getTotalElements());
    }

    @Test
    void deleteById_ShouldDeletedLesson_WhenLessonExists() {
        when(mockLessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));

        lessonServiceImpl.deleteById(lessonId);

        verify(mockLessonRepository).findById(lessonId);
        verify(mockLessonRepository).deleteById(lessonId);
    }

    @Test
    void deleteById_ShouldThrowEntityNotFoundException_WhenLessonDoesNotExists() {
        when(mockLessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonServiceImpl.deleteById(lessonId));

        assertEquals("Lesson with ID " + lessonId + " not found.", exception.getMessage());
        verify(mockLessonRepository).findById(lessonId);
        verify(mockLessonRepository, never()).deleteById(lessonId);
    }

    @Test
    void update_ShouldUpdateLesson_WhenLessonExists() {
        when(mockLessonRepository.findById(lessonId)).thenReturn(Optional.of(lesson));
        when(mockLessonsDTOConverter.toLesson(lessonDTO)).thenReturn(lesson);

        lessonServiceImpl.update(lessonDTO);

        verify(mockLessonRepository).findById(lessonId);
        verify(mockLessonsDTOConverter).toLesson(lessonDTO);
        verify(mockLessonRepository).save(lesson);
    }

    @Test
    void update_ShouldThrowEntityNotFoundException_WhenLessonDoesNotExists() {
        when(mockLessonRepository.findById(lessonId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> lessonServiceImpl.update(lessonDTO));

        assertEquals("Lesson with ID " + lessonId + " not found.", exception.getMessage());
        verify(mockLessonRepository).findById(lessonId);
        verify(mockLessonsDTOConverter, never()).toLesson(lessonDTO);
        verify(mockLessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void getScheduleBetween_ShouldReturnLessonsAsDTOsSortedByStartTime_WhenLessonsIsExists() {
        LocalDateTime start = LocalDateTime.of(2025, 1, 10, 7, 0);
        LocalDateTime end = LocalDateTime.of(2025, 1, 10, 23, 0);

        Lesson lesson1 = new Lesson();
        lesson1.setTeacher(teacher);
        lesson1.setType(LessonType.LECTURE);
        lesson1.setStartTime(LocalDateTime.of(2025, 1, 10, 9, 0));
        lesson1.setEndTime(LocalDateTime.of(2025, 1, 10, 9, 45));

        Lesson lesson2 = new Lesson();
        lesson2.setTeacher(teacher);
        lesson2.setType(LessonType.PRACTICE);
        lesson2.setStartTime(LocalDateTime.of(2025, 1, 10, 8, 0));
        lesson2.setEndTime(LocalDateTime.of(2025, 1, 10, 8, 45));

        LessonDTO lessonDTO1 = new LessonDTO();
        lessonDTO1.setPersonDTO(personDTO);
        lessonDTO1.setTypeLesson(String.valueOf(LessonType.LECTURE));
        lessonDTO1.setStartTime(LocalDateTime.of(2025, 1, 10, 9, 0));
        lessonDTO1.setEndTime(LocalDateTime.of(2025, 1, 10, 9, 45));

        LessonDTO lessonDTO2 = new LessonDTO();
        lessonDTO2.setPersonDTO(personDTO);
        lessonDTO2.setTypeLesson(String.valueOf(LessonType.PRACTICE));
        lessonDTO2.setStartTime(LocalDateTime.of(2025, 1, 10, 8, 0));
        lessonDTO2.setEndTime(LocalDateTime.of(2025, 1, 10, 8, 45));

        when(mockLessonRepository.findByStartTimeBetweenOrderByStartTimeAsc(start, end)).thenReturn(List.of(lesson1, lesson2));
        when(mockLessonsDTOConverter.toLessonsDTO(List.of(lesson1, lesson2))).thenReturn(List.of(lessonDTO1, lessonDTO2));
        lessonServiceImpl.getScheduleBetween(start, end);

        List<LessonDTO> result = lessonServiceImpl.getScheduleBetween(start, end);

        assertThat(result).hasSize(2);
        assertEquals(lesson1.getTeacher().getEmail(), result.get(0).getPersonDTO().getEmail());
        assertEquals(lesson1.getType().name(), result.get(0).getTypeLesson());
        assertEquals(lesson1.getStartTime(), result.get(0).getStartTime());
        assertEquals(lesson1.getEndTime(), result.get(0).getEndTime());
    }

    @Test
    void getDailySchedule_ShouldReturnScheduleMap_WhenLessonsListIsProvided() {
        // Given
        LocalDateTime date1 = LocalDateTime.of(2025, 1, 15, 9, 0);
        LocalDateTime date2 = LocalDateTime.of(2025, 1, 15, 10, 30);

        LessonDTO lessonDTO1 = new LessonDTO();
        lessonDTO1.setId(1);
        lessonDTO1.setPersonDTO(personDTO);
        lessonDTO1.setStartTime(date1);
        lessonDTO1.setEndTime(date1.plusMinutes(45));
        lessonDTO1.setTypeLesson("LECTURE");

        LessonDTO lessonDTO2 = new LessonDTO();
        lessonDTO2.setId(2);
        lessonDTO2.setPersonDTO(personDTO);
        lessonDTO2.setStartTime(date2);
        lessonDTO2.setEndTime(date2.plusMinutes(45));
        lessonDTO2.setTypeLesson("PRACTICE");

        List<LessonDTO> lessons = List.of(lessonDTO1, lessonDTO2);

        Map<String, Object> result = lessonServiceImpl.getDailySchedule(lessons);

        assertNotNull(result);
        assertFalse(result.isEmpty());

    }

    @Test
    void getDailySchedule_ShouldReturnEmptyOrDefaultSchedule_WhenLessonsListIsEmpty() {
        List<LessonDTO> emptyLessons = List.of();
        Map<String, Object> result = lessonServiceImpl.getDailySchedule(emptyLessons);
        assertNotNull(result);
    }


}