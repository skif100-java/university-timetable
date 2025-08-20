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
import ua.com.foxminded.university_schedule.dto.DailyScheduleDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.PersonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.LessonExistsException;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.model.enums.LessonType;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
    void findLessonsForWeek_ShouldReturnLessonsForCurrentWeek_WhenWeekOffsetIsZero() {
        int weekOffset = 0;
        int groupId = 1;

        LocalDate currentMonday = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate currentSunday = currentMonday.plusDays(6);
        LocalDateTime startOfMonday = currentMonday.atStartOfDay();
        LocalDateTime endOfSunday = currentSunday.atTime(LocalTime.MAX);

        GroupDTO groupDTO = new GroupDTO();
        groupDTO.setId(groupId);

        LessonDTO lessonForGroup = new LessonDTO();
        lessonForGroup.setId(1);
        lessonForGroup.setStartTime(startOfMonday.plusHours(9));
        lessonForGroup.setGroupsDTO(List.of(groupDTO));

        LessonDTO lessonForOtherGroup = new LessonDTO();
        lessonForOtherGroup.setId(2);
        lessonForOtherGroup.setStartTime(startOfMonday.plusHours(10));
        GroupDTO otherGroup = new GroupDTO();
        otherGroup.setId(2);
        lessonForOtherGroup.setGroupsDTO(List.of(otherGroup));

        List<Lesson> foundLessons = List.of(new Lesson(), new Lesson());
        List<LessonDTO> allLessonsDTO = List.of(lessonForGroup, lessonForOtherGroup);

        when(mockLessonRepository.findByStartTimeBetweenOrderByStartTimeAsc(startOfMonday, endOfSunday))
                .thenReturn(foundLessons);
        when(mockLessonsDTOConverter.toLessonsDTO(foundLessons)).thenReturn(allLessonsDTO);

        List<LessonDTO> result = lessonServiceImpl.findLessonsForWeek(weekOffset, groupId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(lessonForGroup);
        assertThat(result.get(0).getGroupsDTO().get(0).getId()).isEqualTo(groupId);

        verify(mockLessonRepository).findByStartTimeBetweenOrderByStartTimeAsc(startOfMonday, endOfSunday);
        verify(mockLessonsDTOConverter).toLessonsDTO(foundLessons);
    }

    @Test
    void getScheduleForGroup_ShouldReturnDailySchedule_WhenDateAndGroupIdProvided() {
        String date = "2024-03-15";
        int groupId = 2;
        LocalDate targetDate = LocalDate.parse(date);
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        GroupDTO groupDTO = new GroupDTO();
        groupDTO.setId(groupId);

        LessonDTO lesson1 = new LessonDTO();
        lesson1.setId(10);
        lesson1.setStartTime(startOfDay.plusHours(9));
        lesson1.setEndTime(startOfDay.plusHours(10).plusMinutes(30));
        lesson1.setGroupsDTO(List.of(groupDTO));

        LessonDTO lesson2 = new LessonDTO();
        lesson2.setId(11);
        lesson2.setStartTime(startOfDay.plusHours(11));
        lesson2.setEndTime(startOfDay.plusHours(12).plusMinutes(30));
        lesson2.setGroupsDTO(List.of(groupDTO));

        List<Lesson> foundLessons = List.of(new Lesson(), new Lesson());
        List<LessonDTO> lessonsDTO = List.of(lesson1, lesson2);

        when(mockLessonRepository.findLessonsForGroupBetween(groupId, startOfDay, endOfDay))
                .thenReturn(foundLessons);
        when(mockLessonsDTOConverter.toLessonsDTO(foundLessons)).thenReturn(lessonsDTO);

        DailyScheduleDTO result = lessonServiceImpl.getScheduleForGroup(date, groupId);

        assertNotNull(result);
        assertThat(result.getDate()).isEqualTo(targetDate);
        assertThat(result.getDayOfWeek()).isEqualTo("Friday");
        assertNotNull(result.getSlots());

        verify(mockLessonRepository).findLessonsForGroupBetween(groupId, startOfDay, endOfDay);
        verify(mockLessonsDTOConverter).toLessonsDTO(foundLessons);
    }

    @Test
    void getScheduleForTeacher_ShouldReturnDailySchedule_WhenDateAndTeacherIdProvided() {
        String date = "2024-03-20";
        int teacherId = 5;
        LocalDate targetDate = LocalDate.parse(date);
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        PersonDTO teacherDTO = new PersonDTO();
        teacherDTO.setId(teacherId);
        teacherDTO.setEmail("teacher@example.com");

        LessonDTO lesson1 = new LessonDTO();
        lesson1.setId(20);
        lesson1.setStartTime(startOfDay.plusHours(8));
        lesson1.setEndTime(startOfDay.plusHours(9).plusMinutes(30));
        lesson1.setPersonDTO(teacherDTO);

        LessonDTO lesson2 = new LessonDTO();
        lesson2.setId(21);
        lesson2.setStartTime(startOfDay.plusHours(10)); // 10:00
        lesson2.setEndTime(startOfDay.plusHours(11).plusMinutes(30));
        lesson2.setPersonDTO(teacherDTO);

        List<Lesson> foundLessons = List.of(new Lesson(), new Lesson());
        List<LessonDTO> lessonsDTO = List.of(lesson1, lesson2);

        when(mockLessonRepository.findLessonsForTeacherBetween(teacherId, startOfDay, endOfDay))
                .thenReturn(foundLessons);
        when(mockLessonsDTOConverter.toLessonsDTO(foundLessons)).thenReturn(lessonsDTO);

        DailyScheduleDTO result = lessonServiceImpl.getScheduleForTeacher(date, teacherId);

        assertNotNull(result);
        assertThat(result.getDate()).isEqualTo(targetDate);
        assertThat(result.getDayOfWeek()).isEqualTo("Wednesday");
        assertNotNull(result.getSlots());

        verify(mockLessonRepository).findLessonsForTeacherBetween(teacherId, startOfDay, endOfDay);
        verify(mockLessonsDTOConverter).toLessonsDTO(foundLessons);
    }
}