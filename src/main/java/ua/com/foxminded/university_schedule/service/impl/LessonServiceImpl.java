package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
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
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.LessonService;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;
    private final LessonsDTOConverter lessonsDTOConverter;
    private final TeacherRepository teacherRepository;

    public LessonServiceImpl(LessonRepository lessonRepository, LessonsDTOConverter lessonsDTOConverter, TeacherRepository teacherRepository) {
        this.lessonRepository = lessonRepository;
        this.lessonsDTOConverter = lessonsDTOConverter;
        this.teacherRepository = teacherRepository;
    }

    @Override
    @Transactional
    public void save(LessonDTO lessonDTO) {
        Lesson lesson = lessonsDTOConverter.toLesson(lessonDTO);
        checkIfExists(lesson);
        lessonRepository.save(lesson);
        LOGGER.debug("Saved lesson");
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

    private Lesson findByIdOrThrow(int id) {
        return lessonRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Lesson", id));
    }

    private void checkTeacherIfExists(String mail) {
        if (teacherRepository.findByEmail(mail).isPresent()) {
            throw new EntityAlreadyExistsException("Teacher", mail);
        }
    }

    private void checkIfExists(Lesson lesson) {
        checkTeacherIfExists(lesson.getTeacher().getEmail());
        if (lessonRepository.findByTeacherAndStartTime(lesson.getTeacher(), lesson.getStartTime()).isPresent()) {
            throw new EntityAlreadyExistsException("Lesson", "Teacher and Start time");
        }
    }
}
