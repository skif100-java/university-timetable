package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.LessonsDTOConverter;
import ua.com.foxminded.university_schedule.dto.DailyScheduleDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.dto.LessonSlotDTO;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.LessonExistsException;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.LessonService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.function.Predicate;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);

    private static final List<LocalTime> LESSON_START_TIME = List.of(
            LocalTime.of(8,0),
            LocalTime.of(9,0),
            LocalTime.of(10,5),
            LocalTime.of(11,10),
            LocalTime.of(12,10),
            LocalTime.of(13,10)
    );

    private static final List<LocalTime> LESSON_END_TIME = List.of(
            LocalTime.of(8,45),
            LocalTime.of(9,45),
            LocalTime.of(10,50),
            LocalTime.of(11,55),
            LocalTime.of(12,55),
            LocalTime.of(13,55)
    );
    private static final List<String> BREAK_SCHEDULE = List.of(
            "15 minutes",
            "20 minutes",
            "20 minutes",
            "15 minutes",
            "15 minutes"
    );

    private final LessonRepository lessonRepository;
    private final LessonsDTOConverter lessonsDTOConverter;
    private final TeacherRepository teacherRepository;

    public LessonServiceImpl(LessonRepository lessonRepository, LessonsDTOConverter lessonsDTOConverter,
                             TeacherRepository teacherRepository) {
        this.lessonRepository = lessonRepository;
        this.lessonsDTOConverter = lessonsDTOConverter;
        this.teacherRepository = teacherRepository;
    }

    @Override
    @Transactional
    public void save(LessonDTO lessonDTO) {
        Lesson lesson = lessonsDTOConverter.toLesson(lessonDTO);
        checkIfExists(lesson.getTeacher(), lesson.getStartTime());
        lessonRepository.save(lesson);
        LOGGER.debug("Saved lesson");
    }

    @Transactional
    @Override
    public void update(LessonDTO lessonDTO) {
        findByIdOrThrow(lessonDTO.getId());
        Lesson lesson = lessonsDTOConverter.toLesson(lessonDTO);
        lessonRepository.save(lesson);
        LOGGER.debug("The lesson has been updated.");
    }

    @Override
    public LessonDTO findByIdAsDTO(int id) {
        Lesson lesson = findByIdOrThrow(id);
        LOGGER.info("Retrieve lessons with ID: {}", id);
        return lessonsDTOConverter.toLessonDTO(lesson);
    }

    @Override
    public Page<LessonDTO> findAllAsDTO(Pageable pageable) {
        Page<Lesson> lessons = lessonRepository.findAll(pageable);
        LOGGER.info("Retrieved lessons. Page: {}, Size: {}, Total count: {}", lessons.getNumber(), lessons.getSize(),
                lessons.getTotalElements());
        return lessons.map(lessonsDTOConverter::toLessonDTO);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        findByIdOrThrow(id);
        lessonRepository.deleteById(id);
        LOGGER.info("Lesson was deleted");
    }

    @Override
    public List<LessonDTO> findLessonsForWeek(int weekOffset, int groupId) {
        LocalDate monday = LocalDate.now()
                .with(DayOfWeek.MONDAY)
                .plusWeeks(weekOffset);
        LocalDate sanday = monday.plusDays(6);

        LocalDateTime startOfMonday =  monday.atStartOfDay();
        LocalDateTime endOfSunday =  sanday.atTime(LocalTime.MAX);

        Predicate<LessonDTO> byGroup = lesson -> belongsToGroup(lesson, groupId);
        return filterLessons(findLessonsBetween(startOfMonday, endOfSunday), byGroup);
    }

    private List<LessonDTO> filterLessons(List<LessonDTO> lessons, Predicate<LessonDTO> predicate) {
        return lessons.stream().filter(predicate).toList();
    }

    private boolean belongsToGroup(LessonDTO lesson, int groupId) {
        return lesson.getGroupsDTO().stream().anyMatch(g -> g.getId() == groupId);
    }

    @Override
    public DailyScheduleDTO getScheduleForGroup(String date, int groupId) {
        return getDailySchedule(date, findLessonsForGroup(date, groupId));
    }

    @Override
    public DailyScheduleDTO getScheduleForTeacher(String date, int teacherId) {
        return getDailySchedule(date, findLessonsForTeacher(date, teacherId));
    }

    private DailyScheduleDTO getDailySchedule(String date, List<LessonDTO> lessons) {
        LocalDate targetDate = resolvedDate(date);
        List<LessonSlotDTO> dailySchedule = createDailySchedule(lessons);

        return DailyScheduleDTO.builder()
                .date(targetDate)
                .dayOfWeek(getDayOfWeek(targetDate.getDayOfWeek()))
                .slots(dailySchedule)
                .build();
    }

    private List<LessonDTO> findLessonsBetween(LocalDateTime startTime, LocalDateTime endTime) {
        List<Lesson> lessons = lessonRepository.findByStartTimeBetweenOrderByStartTimeAsc(startTime, endTime);
        return lessonsDTOConverter.toLessonsDTO(lessons);
    }

    private List<LessonDTO> findLessonsForGroup(String date, int groupId) {
        LocalDateTime startTime = resolvedDate(date).atStartOfDay();
        LocalDateTime endTime = resolvedDate(date).atTime(LocalTime.MAX);
        return lessonsDTOConverter.toLessonsDTO(
                lessonRepository.findLessonsForGroupBetween(groupId,startTime, endTime));
    }

    private List<LessonDTO> findLessonsForTeacher(String date, int teacherId) {
        LocalDateTime startTime = resolvedDate(date).atStartOfDay();
        LocalDateTime endTime = resolvedDate(date).atTime(LocalTime.MAX);
        return lessonsDTOConverter.toLessonsDTO(
                lessonRepository.findLessonsForTeacherBetween(teacherId, startTime, endTime));
    }

    private Lesson findByIdOrThrow(int id) {
        return lessonRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Lesson", id));
    }

    private void findByTeacherIdOrThrow(int id) {
        teacherRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Teacher", id));
    }

    private void checkIfExists(Teacher teacher, LocalDateTime startTime) {
        findByTeacherIdOrThrow(teacher.getId());
        if (lessonRepository.findByTeacherAndStartTime(teacher, startTime).isPresent()) {
            throw new LessonExistsException("Lesson", "Teacher and Start time");
        }
    }

    private List<LessonSlotDTO> createDailySchedule(List<LessonDTO> lessons) {
        List<LessonSlotDTO> schedule = new ArrayList<>();

        for (int num = 1; num <= LESSON_END_TIME.size(); num++) {
            int index = num - 1;
            LessonDTO lesson = findLessonByTime(lessons, index);

           LessonSlotDTO slot = LessonSlotDTO.builder()
                   .number(num)
                   .startTime(LESSON_START_TIME.get(index))
                   .endTime(LESSON_END_TIME.get(index))
                   .hasLesson(lesson != null)
                   .lesson(lesson)
                   .breakDuration(index < BREAK_SCHEDULE.size() ? BREAK_SCHEDULE.get(index) : null)
                   .build();

            schedule.add(slot);
        }
        return schedule;
    }

    private LessonDTO findLessonByTime(List<LessonDTO> lessons, int lessonNumber) {
        LocalTime startTime = LESSON_START_TIME.get(lessonNumber);
        LocalTime endTime = LESSON_END_TIME.get(lessonNumber);


        return lessons.stream()
                .filter(lesson -> lesson.getStartTime().toLocalTime().equals(startTime) &&
                                          lesson.getEndTime().toLocalTime().equals(endTime))
                .findFirst()
                .orElse(null);
    }

    private LocalDate resolvedDate(String date) {
        return Optional.ofNullable(date)
                .filter(s -> !s.isEmpty())
                .map(LocalDate::parse)
                .orElse(LocalDate.now());
    }

    private String getDayOfWeek(DayOfWeek dayOfWeek) {
        return dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
