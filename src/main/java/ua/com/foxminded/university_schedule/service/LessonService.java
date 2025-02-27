package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.LessonDTO;

import java.util.Optional;

@Service
public interface LessonService {

    void save(LessonDTO lessonDTO);

    Optional<LessonDTO> findByIdAsDTO(int id);

    Page<LessonDTO> findAllAsDTO(Pageable pageable);

    void deleteById(int id);
}
