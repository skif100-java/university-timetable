package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.CourseDTO;
import ua.com.foxminded.university_schedule.model.Course;


@Service
public interface CourseService {

    void save(CourseDTO courseDTO);

    CourseDTO findByIdAsDTO(int id);

    Page<CourseDTO> findAllAsDTO(Pageable pageable);

    void deleteById(int id);

    void checkIfExists(Course course);
}
