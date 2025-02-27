package ua.com.foxminded.university_schedule.service.impl;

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

import java.util.Optional;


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
    public void save(FacultyDTO facultyDTO) {
        checkIfExists(facultyDTO.getName());
        facultyRepository.save(facultyDTOConverter.convert(facultyDTO));
        LOGGER.debug("Saved faculty");
    }

    @Override
    public Page<FacultyDTO> findAllAsDTO(Pageable pageable) {
        Page<Faculty> faculties = facultyRepository.findAll(pageable);
        LOGGER.info("Retrieved faculties. Page: {}, Size: {}, Total count: {}", faculties.getNumber(), faculties.getSize(),
                faculties.getTotalElements());
        return faculties.map(facultyDTOConverter::convert);
    }

    @Override
    public Optional<FacultyDTO> findByIdAsDTO(int id) {
        findByIdOtThrow(id);
        LOGGER.info("Retrieved faculty with ID: {}", id);
        Optional<Faculty> faculty = facultyRepository.findById(id);
        return faculty.map(facultyDTOConverter::convert);
    }

    @Override
    public void deleteById(int id) {
        findByIdOtThrow(id);
        facultyRepository.deleteById(id);
        LOGGER.info("Faculty with ID: {} was deleted", id);
    }

    private void findByIdOtThrow(int id) {
        facultyRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Faculty", id));
    }

    private void checkIfExists(String name) {
        if (facultyRepository.findByName(name).isPresent()) {
            throw  new EntityAlreadyExistsException("Faculty", "name" + name);
        }
    }
}
