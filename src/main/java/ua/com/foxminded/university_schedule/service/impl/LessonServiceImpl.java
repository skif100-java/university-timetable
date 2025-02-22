package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.LessonsDTOConverter;
import ua.com.foxminded.university_schedule.dto.LessonsDTO;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.repository.LessonRepository;
import ua.com.foxminded.university_schedule.service.LessonService;

import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;
    private final LessonsDTOConverter lessonsDTOConverter;

    public LessonServiceImpl(LessonRepository lessonRepository, LessonsDTOConverter lessonsDTOConverter) {
        this.lessonRepository = lessonRepository;
        this.lessonsDTOConverter = lessonsDTOConverter;
    }

    @Override
    public List<LessonsDTO> getAllLessonsDTO() {
        return lessonsDTOConverter.convertLessonsDTOWithTeacher(findAll());
    }

    @Override
    public List<Lesson> getAllLessons() {
        return findAll();
    }

    private List<Lesson> findAll() {
        List<Lesson> lessons = lessonRepository.findAll();
        LOGGER.info("Retrieved all lessons. Total count: {}", lessons.size());
        return lessons;
    }
}
