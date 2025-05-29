package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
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

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeacherServiceImpl.class);
    private static final String TEACHER = "Teacher";

    private final TeacherRepository teacherRepository;
    private final TeacherDTOConverter teacherDTOConverter;

    public TeacherServiceImpl(TeacherRepository teacherRepository, TeacherDTOConverter teacherDTOConverter) {
        this.teacherRepository = teacherRepository;
        this.teacherDTOConverter = teacherDTOConverter;
    }

    @Override
    @Transactional
    public void save(TeacherDTO teacherDTO) {
        Teacher teacher = teacherDTOConverter.toTeacher(teacherDTO);
        checkIfExists(teacher);
        teacherRepository.save(teacher);
        LOGGER.debug("Saved teacher");
    }

    @Override
    public Page<TeacherDTO> findAllAsDTO(Pageable pageable) {
        Page<Teacher> teachers = teacherRepository.findAll(pageable);
        LOGGER.info("Retrieved teachers. Page: {}, Size: {}, Total count: {}", teachers.getNumber(), teachers.getSize(),
                teachers.getTotalElements());
        return teachers.map(teacherDTOConverter::toTeacherDTO);
    }

    @Override
    public List<TeacherDTO> findAllAsDTO() {
        List<Teacher> teachers = teacherRepository.findAll();
        LOGGER.info("Retrieved teachers. Total count: {}", teachers.size());
        return teacherDTOConverter.toListTeacher(teachers);
    }

    @Override
    public TeacherDTO findByIdAsDTO(int id) {
        Teacher teacher = findByIdOrThrow(id);
        LOGGER.info("Teacher found with ID: {}", id);
        return teacherDTOConverter.toTeacherDTO(teacher);
    }

    @Override
    public Teacher findByEmail(String email) {
        LOGGER.info("Retrieving teacher's email");
        return teacherRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException(TEACHER, email));
    }

    @Override
    public void checkIfExists(Teacher teacher) {
        if (teacherRepository.findByEmail(teacher.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException(TEACHER, teacher.getEmail());
        }
    }

    private Teacher findByIdOrThrow(int id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(TEACHER, id));
    }
}
