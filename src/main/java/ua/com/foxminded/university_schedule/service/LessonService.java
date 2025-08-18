package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.LessonDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public interface LessonService {

    void save(LessonDTO lessonDTO);

    @Transactional
    void update(LessonDTO lessonDTO);

    LessonDTO findByIdAsDTO(int id);

    Page<LessonDTO> findAllAsDTO(Pageable pageable);

    void deleteById(int id);

    List<LessonDTO> getScheduleBetween(LocalDateTime startDataTime, LocalDateTime endDataTime);

    Map<String, Object> getDailySchedule(List<LessonDTO> createDailySchedule);
}
