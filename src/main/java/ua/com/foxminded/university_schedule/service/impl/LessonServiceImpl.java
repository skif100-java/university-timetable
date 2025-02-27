package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.LessonsDTOConverter;
import ua.com.foxminded.university_schedule.dto.LessonDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.service.ClassroomService;
import ua.com.foxminded.university_schedule.service.CourseService;
import ua.com.foxminded.university_schedule.service.LessonService;
import ua.com.foxminded.university_schedule.service.TeacherService;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;
    private final LessonsDTOConverter lessonsDTOConverter;
    private final TeacherService teacherService;
    private final ClassroomService classroomService;
    private final CourseService courseService;

    public LessonServiceImpl(LessonRepository lessonRepository, LessonsDTOConverter lessonsDTOConverter, TeacherService teacherService,
                             ClassroomService classroomService, CourseService courseService) {
        this.lessonRepository = lessonRepository;
        this.lessonsDTOConverter = lessonsDTOConverter;
        this.teacherService = teacherService;
        this.classroomService = classroomService;
        this.courseService = courseService;
    }

    @Override
    public void save(LessonDTO lessonDTO) {
        Lesson lesson = lessonsDTOConverter.convert(lessonDTO);
        checkIfExists(lesson);
        lessonRepository.save(lesson);
        LOGGER.debug("Saved lesson");
    }

    @Override
    public LessonDTO findByIdAsDTO(int id) {
        Lesson lesson = findByIdOrThrow(id);
        LOGGER.info("Retrieve lessons with ID: {}", id);
        return lessonsDTOConverter.convert(lesson);
    }

    @Override
    public Page<LessonDTO> findAllAsDTO(Pageable pageable) {
        Page<Lesson> lessons = lessonRepository.findAll(pageable);
        LOGGER.info("Retrieved lessons. Page: {}, Size: {}, Total count: {}", lessons.getNumber(), lessons.getSize(),
                lessons.getTotalElements());
        return lessons.map(lessonsDTOConverter::convert);
    }

    @Override
    public void deleteById(int id) {
        findByIdOrThrow(id);
        lessonRepository.deleteById(id);
        LOGGER.info("Lesson was deleted");
    }

    private Lesson findByIdOrThrow(int id) {
        return lessonRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Lessons", id));
    }

    private void checkIfExists(Lesson lesson) {
       teacherService.checkIfExistsEmail(lesson.getTeacher().getEmail());
       classroomService.checkIfExists(lesson.getClassroom());
       courseService.checkIfExists(lesson.getCourse());
        if (lessonRepository.findByTeacherAndStartTimeAndEndTimeAndClassroomAndCourse(lesson.getTeacher(), lesson.getStartTime(), lesson.getEndTime(),
                lesson.getClassroom(), lesson.getCourse()).isPresent()) {
            throw new EntityAlreadyExistsException("Lessons", "Teacher, Time and Classroom");
        }
    }
}
