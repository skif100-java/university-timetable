package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.TeacherDTOConverter;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.Optional;

@Service
public class TeacherServiceImpl implements TeacherService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeacherServiceImpl.class);

    private final TeacherRepository teacherRepository;
    private final TeacherDTOConverter teacherDTOConverter;

    public TeacherServiceImpl(TeacherRepository teacherRepository, TeacherDTOConverter teacherDTOConverter) {
        this.teacherRepository = teacherRepository;
        this.teacherDTOConverter = teacherDTOConverter;
    }

    @Override
    public void save(TeacherDTO teacherDTO) {
        checkIfExistsEmail(teacherDTO.getEmail());
        teacherRepository.save(teacherDTOConverter.convert(teacherDTO));
        LOGGER.debug("Saved teacher");
    }

    @Override
    public Page<TeacherDTO> findAllAsDTOS(Pageable pageable) {
        Page<Teacher> teachers = teacherRepository.findAll(pageable);
        LOGGER.info("Retrieved teachers. Page: {}, Size: {}, Total count: {}", teachers.getNumber(), teachers.getSize(),
                teachers.getTotalElements());
        return teachers.map(teacherDTOConverter::convert);
    }

    @Override
    public Optional<TeacherDTO> findByIdAsDTO(int id) {
        findByIdOrThrow(id);
        Optional<Teacher> teacher = teacherRepository.findById(id);
        LOGGER.info("Teacher found with ID: {}", id);
        return teacher.map(teacherDTOConverter::convert);
    }

    @Override
    public Teacher findByEmail(String email) {
        LOGGER.info("Retrieving teacher's email");
        return teacherRepository.findByEmail(email).orElseThrow(() -> new EntityAlreadyExistsException("Teacher", email));
    }

    @Override
    public void checkIfExistsEmail(String email) {
        if (teacherRepository.findByEmail(email).isPresent()) {
            throw new EntityAlreadyExistsException("Teacher", "email");
        }
    }

    private void findByIdOrThrow(int id) {
        teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with ID: ", id));
    }
}
