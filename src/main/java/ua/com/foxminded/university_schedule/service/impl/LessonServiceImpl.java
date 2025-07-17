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
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.LessonService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;
    private final LessonsDTOConverter lessonsDTOConverter;
    private final TeacherRepository teacherRepository;
    private final GroupRepository groupRepository;

    public LessonServiceImpl(LessonRepository lessonRepository, LessonsDTOConverter lessonsDTOConverter,
                             TeacherRepository teacherRepository, GroupRepository groupRepository) {
        this.lessonRepository = lessonRepository;
        this.lessonsDTOConverter = lessonsDTOConverter;
        this.teacherRepository = teacherRepository;
        this.groupRepository = groupRepository;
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
        Lesson lesson = lessonsDTOConverter.toLesson(lessonDTO);
        findByIdOrThrow(lesson.getId());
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

    private List<Group> groups(List<String> stringIds) {
        List<Integer> ids = stringIds.stream()
                .map(Integer::parseInt)
                .toList();
        return groupRepository.findAllById(ids);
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
}
