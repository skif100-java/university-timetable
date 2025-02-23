package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.StudentDTO;

import java.util.List;

@Service
public interface StudentService {

    List<StudentDTO> findAllAsDTO();
}
