package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.LessonDTO;

import java.util.List;

@Service
public interface LessonService {

    public List<LessonDTO> findAllAsDTO();
}
