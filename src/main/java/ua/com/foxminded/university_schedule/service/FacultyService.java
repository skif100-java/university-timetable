package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Faculty;

import java.util.List;

@Service
public interface FacultyService {

    List<Faculty> findAll();
}
