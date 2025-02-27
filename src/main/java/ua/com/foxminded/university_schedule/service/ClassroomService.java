package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.model.Classroom;

import java.util.Optional;

@Service
public interface ClassroomService {

    void save(ClassroomDTO classroomDTO);

    Optional<ClassroomDTO> findByIdAsDTO(int id);

    void deleteById(int id);

    Page<ClassroomDTO> findAllAsDTO(Pageable pageable);

    void checkIfExists(Classroom classroom);
}
