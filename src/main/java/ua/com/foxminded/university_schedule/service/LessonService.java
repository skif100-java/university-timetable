package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Lesson;

import java.util.List;

@Service
public interface LessonService {

    List<Lesson> findAll();
}
