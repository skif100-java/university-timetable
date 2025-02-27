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
import ua.com.foxminded.university_schedule.service.LessonService;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.Optional;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;
    private final LessonsDTOConverter lessonsDTOConverter;
    private final TeacherService teacherService;
    private final ClassroomService classroomService;

    public LessonServiceImpl(LessonRepository lessonRepository, LessonsDTOConverter lessonsDTOConverter, TeacherService teacherService,
                             ClassroomService classroomService) {
        this.lessonRepository = lessonRepository;
        this.lessonsDTOConverter = lessonsDTOConverter;
        this.teacherService = teacherService;
        this.classroomService = classroomService;
    }

    @Override
    public void save(LessonDTO lessonDTO) {
        Lesson lesson = lessonsDTOConverter.convert(lessonDTO);
        checkIfExists(lesson);
        lessonRepository.save(lesson);
        LOGGER.debug("Saved lesson");
    }

    @Override
    public Optional<LessonDTO> findByIdAsDTO(int id) {
        findByIdOrThrow(id);
        Optional<Lesson> lesson = lessonRepository.findById(id);
        return lesson.map(lessonsDTOConverter::convert);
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

    private void findByIdOrThrow(int id) {
        lessonRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Lessons", id));
    }

    private void checkIfExists(Lesson lesson) {
       teacherService.checkIfExistsEmail(lesson.getTeacher().getEmail());
       classroomService.checkIfExists(lesson.getClassroom());
        if (lessonRepository.findByTeacherAndStartTimeAndEndTimeAndClassroom(lesson.getTeacher(), lesson.getStartTime(), lesson.getEndTime(),
                lesson.getClassroom()).isPresent()) {
            throw new EntityAlreadyExistsException("Lessons", "Teacher, Time and Classroom");
        }
    }
}
