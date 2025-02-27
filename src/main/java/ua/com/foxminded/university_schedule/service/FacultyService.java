package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;

import java.util.Optional;

@Service
public interface FacultyService {

    public Page<FacultyDTO> findAllAsDTO(Pageable pageable);

    Optional<FacultyDTO> findByIdAsDTO(int id);

    void save(FacultyDTO facultyDTO);

    void deleteById(int id);
}
