package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;

import java.util.List;

@Service
public interface FacultyService {

    public List<FacultyDTO> getAllAsDTO();
}
