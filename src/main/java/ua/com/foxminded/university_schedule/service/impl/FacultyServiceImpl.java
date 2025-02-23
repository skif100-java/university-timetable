package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.FacultyDTOConverter;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.model.Faculty;
import ua.com.foxminded.university_schedule.repository.FacultyRepository;
import ua.com.foxminded.university_schedule.service.FacultyService;


@Service
public class FacultyServiceImpl implements FacultyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FacultyServiceImpl.class);

    private final FacultyRepository facultyRepository;
    private final FacultyDTOConverter facultyDTOConverter;

    public FacultyServiceImpl(FacultyRepository facultyRepository, FacultyDTOConverter facultyDTOConverter) {
        this.facultyRepository = facultyRepository;
        this.facultyDTOConverter = facultyDTOConverter;
    }

    @Override
    public Page<FacultyDTO> findAllAsDTO(Pageable pageable) {
        Page<Faculty> faculties = facultyRepository.findAll(pageable);
        LOGGER.info("Retrieved faculties. Page: {}, Size: {}, Total count: {}", faculties.getNumber(), faculties.getSize(),
                faculties.getTotalElements());
        return faculties.map(facultyDTOConverter::convert);
    }
}
