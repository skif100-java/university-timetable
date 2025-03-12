package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.FacultyDTOConverter;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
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
    @Transactional
    public void save(FacultyDTO facultyDTO) {
        Faculty faculty = facultyDTOConverter.toFaculty(facultyDTO);
        checkIfExists(faculty);
        facultyRepository.save(faculty);
        LOGGER.debug("Saved faculty");
    }

    @Override
    public Page<FacultyDTO> findAllAsDTO(Pageable pageable) {
        Page<Faculty> faculties = facultyRepository.findAll(pageable);
        LOGGER.info("Retrieved faculties. Page: {}, Size: {}, Total count: {}", faculties.getNumber(), faculties.getSize(),
                faculties.getTotalElements());
        return faculties.map(facultyDTOConverter::toFacultyDTO);
    }

    @Override
    public FacultyDTO findByIdAsDTO(int id) {
        Faculty faculty = findByIdOtThrow(id);
        LOGGER.info("Retrieved faculty with ID: {}", id);
        return facultyDTOConverter.toFacultyDTO(faculty);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        findByIdOtThrow(id);
        facultyRepository.deleteById(id);
        LOGGER.info("Faculty with ID: {} was deleted", id);
    }

    private Faculty findByIdOtThrow(int id) {
        return facultyRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Faculty", id));
    }

    private void checkIfExists(Faculty faculty) {
        if (facultyRepository.findByName(faculty.getName()).isPresent()) {
            throw  new EntityAlreadyExistsException("Faculty", faculty.getName());
        }
    }
}
