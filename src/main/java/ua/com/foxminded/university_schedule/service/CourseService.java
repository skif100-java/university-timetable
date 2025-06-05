package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.CourseDTO;

@Service
public interface CourseService {

    void save(CourseDTO courseDTO);

    @Transactional
    void saveNewCourse(CourseDTO courseDTO);

    @Transactional
    void update(CourseDTO courseDTO);

    CourseDTO findByIdAsDTO(int id);

    Page<CourseDTO> findAllAsDTO(Pageable pageable);

    void deleteById(int id);

    void removeTeacher(int courseId, int teacherId);

    void addTeacher(int courseId, int teacherId);

    void removeGroup(int courseId, int groupId);

    void addGroup(int courseId, int groupId);
}
