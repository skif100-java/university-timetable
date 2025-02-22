package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.model.Classroom;

import java.util.List;
import java.util.Optional;

@Service
public interface ClassroomService {

    List<Classroom> findAll();

    void save(Classroom classroom);

    Optional<ClassroomDTO> findByIdAsDTO(int id);

    void delete(int id);

    Page<ClassroomDTO> findAllAsDTO(Pageable pageable);
}
