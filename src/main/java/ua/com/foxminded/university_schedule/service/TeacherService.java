package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;

import java.util.Optional;

@Service
public interface TeacherService {

    Page<TeacherDTO> findAllAsDTOS(Pageable pageable);

    Optional<TeacherDTO> findByIdAsDTO(int id);
}
