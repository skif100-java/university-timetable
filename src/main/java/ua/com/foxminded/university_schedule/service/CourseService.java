package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.CourseDTO;

import java.util.List;

@Service
public interface CourseService {

    public List<CourseDTO> findAllAsDTO();
}
