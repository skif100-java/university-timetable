package ua.com.foxminded.university_schedule.service.impl;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Lesson;
import ua.com.foxminded.university_schedule.repository.LessonRepository;

import java.util.List;

@Service
public class LessonServiceImpl {

    private final LessonRepository lessonRepository;

    public LessonServiceImpl(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<Lesson> findAll() {
        return lessonRepository.findAll();
    }
}
