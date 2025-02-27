package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;

@Service
public interface FacultyService {

    public Page<FacultyDTO> findAllAsDTO(Pageable pageable);

    void save(FacultyDTO facultyDTO);

    FacultyDTO findByIdAsDTO(int id);

    void deleteById(int id);
}
