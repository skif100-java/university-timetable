package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.FacultyDTOConverter;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.model.Faculty;
import ua.com.foxminded.university_schedule.repository.FacultyRepository;
import ua.com.foxminded.university_schedule.service.FacultyService;

import java.util.List;

@Service
public class FacultyServiceImpl implements FacultyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FacultyServiceImpl.class);

    private final FacultyRepository facultyRepository;
    private final FacultyDTOConverter facultyDTOConverter;

    public FacultyServiceImpl(FacultyRepository facultyRepository, FacultyDTOConverter facultyDTOConverter) {
        this.facultyRepository = facultyRepository;
        this.facultyDTOConverter = facultyDTOConverter;
    }

    private List<Faculty> findAll() {
        List<Faculty> faculties = facultyRepository.findAll();
        LOGGER.info("Retrieved all faculties. Total count: {}", faculties.size());
        return faculties;
    }

    @Override
    public List<FacultyDTO> getAllAsDTOS() {
        return facultyDTOConverter.convertListToDTOS(findAll());
    }

    @Override
    public List<Faculty> getAll() {
        return findAll();
    }
}
