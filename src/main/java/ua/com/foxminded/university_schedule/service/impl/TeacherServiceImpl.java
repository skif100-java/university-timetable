package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.TeacherDTOConverter;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.dto.TeacherRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.*;
import ua.com.foxminded.university_schedule.model.Teacher;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.repository.TeacherRepository;
import ua.com.foxminded.university_schedule.service.TeacherService;

import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeacherServiceImpl.class);
    private static final String TEACHER = "Teacher";

    private final TeacherRepository teacherRepository;
    private final TeacherDTOConverter teacherDTOConverter;
    private final PersonRepository personRepository;
    private final PasswordEncoder encoder;

    public TeacherServiceImpl(TeacherRepository teacherRepository, TeacherDTOConverter teacherDTOConverter, PersonRepository personRepository, PasswordEncoder encoder) {
        this.teacherRepository = teacherRepository;
        this.teacherDTOConverter = teacherDTOConverter;
        this.personRepository = personRepository;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void save(TeacherDTO teacherDTO) {
        Teacher teacher = teacherDTOConverter.toTeacher(teacherDTO);
        checkIfExists(teacher.getEmail());
        teacherRepository.save(teacher);
        LOGGER.debug("Saved teacher");
    }

    @Transactional
    @Override
    public void update(TeacherDTO teacherDTO) {
        Teacher teacher = findByIdOrThrow(teacherDTO.getId());
        teacher.setFirstName(teacherDTO.getFirstName());
        teacher.setLastName(teacherDTO.getLastName());
        teacher.setEmail(teacherDTO.getEmail());
        teacher.setRole(Role.valueOf(teacherDTO.getRole()));
        teacher.setDegree(teacherDTO.getDegree());
        teacherRepository.save(teacher);
        LOGGER.debug("Updated teacher");
    }

    @Transactional
    @Override
    public void saveNewTeacher(TeacherRegisterDTO teacherRegisterDTO) {
        checkIfExistsUser(teacherRegisterDTO.getEmail());
        ifPasswordMatches(teacherRegisterDTO.getPassword(), teacherRegisterDTO.getConfirmPassword());
        Teacher teacher = new Teacher();
        teacher.setFirstName(teacherRegisterDTO.getFirstName());
        teacher.setLastName(teacherRegisterDTO.getLastName());
        teacher.setEmail(teacherRegisterDTO.getEmail());
        teacher.setRole(Role.valueOf(teacherRegisterDTO.getRole()));
        teacher.setDegree(teacherRegisterDTO.getDegree());
        teacher.setPassword(encoder.encode(teacherRegisterDTO.getPassword()));
        teacherRepository.save(teacher);
        LOGGER.debug("New Teacher saved.");
    }

    @Override
    public Page<TeacherDTO> findAllAsDTO(Pageable pageable) {
        Page<Teacher> teachers = teacherRepository.findAll(pageable);
        LOGGER.info("Retrieved teachers. Page: {}, Size: {}, Total count: {}", teachers.getNumber(), teachers.getSize(),
                teachers.getTotalElements());
        return teachers.map(teacherDTOConverter::toTeacherDTO);
    }

    @Transactional
    @Override
    public void deleteById(int id) {
        findByIdOrThrow(id);
        teacherRepository.deleteById(id);
        LOGGER.info("Teacher was deleted with ID: {}", id);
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

    private void checkIfExists(String mail) {
        if (teacherRepository.findByEmail(mail).isPresent()) {
            throw new EntityAlreadyExistsException(TEACHER, mail);
        }
    }

    private Teacher findByIdOrThrow(int id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(TEACHER, id));
    }

    private void checkIfExistsUser(String email) {
        if (personRepository.findByEmail(email).isPresent()) {
            throw new DuplicateTeacherException("Teacher", email);
        }
    }

    private void ifPasswordMatches(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new PasswordChangeException("Passwords do not match.");
        }
    }
}
