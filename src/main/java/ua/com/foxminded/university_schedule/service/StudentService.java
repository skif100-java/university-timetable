package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.StudentDTO;

@Service
public interface StudentService {

    Page<StudentDTO> findAllAsDTO(Pageable pageable);
}
