package ua.com.foxminded.university_schedule.service.impl;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Faculty;
import ua.com.foxminded.university_schedule.repository.FacultyRepository;

import java.util.List;

@Service
public class FacultyServiceImpl {

    private final FacultyRepository facultyRepository;

    public FacultyServiceImpl(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public List<Faculty> findAll(){
        return facultyRepository.findAll();
    }
}
