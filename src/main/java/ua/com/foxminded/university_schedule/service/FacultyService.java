package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.model.Faculty;

import java.util.List;

@Service
public interface FacultyService {

    public List<FacultyDTO> getAllAsDTOS();

    public List<Faculty> getAll();
}
