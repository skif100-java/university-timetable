package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.LessonsDTOConverter;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.LessonExistsException;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.LessonService;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);
    private static final int TIME_TOLERANCE_MINUTES = 5;


    private static final Map<Integer, String> LESSON_SCHEDULE = Map.of(
            1, "08:00-08:45",
            2, "09:00-09:45",
            3, "10:05-10:50",
            4, "11:10-11:55",
            5, "12:10-12:55",
            6, "13:10-13:55"
    );
    private static final Map<Integer, String> BREAK_SCHEDULE = Map.of(
            1, "15 minutes",
            2, "20 minutes",
            3, "20 minutes",
            4, "15 minutes",
            5, "15 minutes"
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
    public List<LessonDTO> getScheduleBetween(LocalDateTime startDataTime, LocalDateTime endDataTime) {
        List<Lesson> lessons = lessonRepository.findByStartTimeBetweenOrderByStartTimeAsc(startDataTime, endDataTime);
        return lessonsDTOConverter.toLessonsDTO(lessons);
    }

    @Override
    public Map<String, Object> getDailySchedule(List<LessonDTO> createDailySchedule) {
        return createDailySchedule(createDailySchedule);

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

    private Map<String, Object> createDailySchedule(List<LessonDTO> lessons) {
        Map<String, Object> schedule = new LinkedHashMap<>();

        for (int num = 1; num <= 6; num++) {
            LessonDTO lesson = findLessonByTime(lessons, num);

            Map<String, Object> period = new HashMap<>();
            period.put("number", num);
            period.put("time", LESSON_SCHEDULE.get(num));
            period.put("hasLesson", lesson != null);
            period.put("lesson", lesson);
            period.put("breakDuration", num < 6 ? BREAK_SCHEDULE.get(num) : null);

            schedule.put("lesson" + num, period);
        }
        return schedule;
    }

    private LessonDTO findLessonByTime(List<LessonDTO> lessons, int lessonNumber) {
        String timeSlot = LESSON_SCHEDULE.get(lessonNumber);
        String[] times = timeSlot.split("-");

        LocalTime startTime = LocalTime.parse(times[0]);
        LocalTime endTime = LocalTime.parse(times[1]);

        return lessons.stream()
                .filter(lesson -> isWithinTolerance(lesson.getStartTime().toLocalTime(), startTime) &&
                                          isWithinTolerance(lesson.getEndTime().toLocalTime(), endTime))
                .findFirst()
                .orElse(null);
    }

    private boolean isWithinTolerance(LocalTime actual, LocalTime expected) {
        return !actual.isBefore(expected.minusMinutes(TIME_TOLERANCE_MINUTES)) &&
                !actual.isAfter(expected.plusMinutes(TIME_TOLERANCE_MINUTES));
    }
}
