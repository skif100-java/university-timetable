package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.DailyScheduleDTO;
import ua.com.foxminded.university_schedule.dto.LessonDTO;

import java.util.List;

@Service
public interface LessonService {

    void save(LessonDTO lessonDTO);

    @Transactional
    void update(LessonDTO lessonDTO);

    LessonDTO findByIdAsDTO(int id);

    Page<LessonDTO> findAllAsDTO(Pageable pageable);

    void deleteById(int id);


    List<LessonDTO> findLessonsForWeek(int weekOffset, int groupId);

    DailyScheduleDTO getScheduleForGroup(String date, int groupId);

    DailyScheduleDTO getScheduleForTeacher(String date, int teacherId);

}
