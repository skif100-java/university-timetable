package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.StudentDTOConverter;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.dto.StudentRegisterDTO;
import ua.com.foxminded.university_schedule.exeption.DuplicateStudentException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.exeption.PasswordChangeException;
import ua.com.foxminded.university_schedule.model.Group;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.model.enums.Role;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.PersonRepository;
import ua.com.foxminded.university_schedule.repository.StudentRepository;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final PersonRepository personRepository;
    private final StudentRepository studentRepository;
    private final StudentDTOConverter studentDTOConverter;
    private final GroupRepository groupRepository;
    private final PasswordEncoder encoder;

    public StudentServiceImpl(PersonRepository personRepository, StudentRepository studentRepository, StudentDTOConverter studentDTOConverter,
                              GroupRepository groupRepository, PasswordEncoder encoder) {
        this.personRepository = personRepository;
        this.studentRepository = studentRepository;
        this.studentDTOConverter = studentDTOConverter;
        this.groupRepository = groupRepository;
        this.encoder = encoder;
    }

    @Transactional
    @Override
    public void save(StudentDTO studentDTO) {
        Student student = studentDTOConverter.toStudent(studentDTO);
        findByIdOrThrow(student.getId());
        studentRepository.save(student);
        LOGGER.debug("Student was saved");
    }

    @Transactional
    public void saveNewStudent(StudentRegisterDTO studentRegisterDTO) {
        checkIfExistsUser(studentRegisterDTO.getEmail());
        ifPasswordMatches(studentRegisterDTO.getPassword(), studentRegisterDTO.getConfirmPassword());
        Group group = groupRepository.findById(studentRegisterDTO.getGroupId()).orElseThrow(() ->
                new EntityNotFoundException("Group", studentRegisterDTO.getGroupId()));

        Student student = new Student();
        student.setFirstName(studentRegisterDTO.getFirstName());
        student.setLastName(studentRegisterDTO.getLastName());
        student.setEmail(studentRegisterDTO.getEmail());
        student.setRole(Role.valueOf(studentRegisterDTO.getRole()));
        student.setPassword(encoder.encode(studentRegisterDTO.getPassword()));
        student.setGroup(group);
        studentRepository.save(student);
        LOGGER.info("New student saved");
    }

    @Transactional
    @Override
    public void changeGroupStudent(int studentId, int groupId) {
        Student student =findByIdOrThrow(studentId);
        Group group = findGroupByIdOrThrow(groupId);
        student.setGroup(group);
        studentRepository.save(student);
        LOGGER.info("Student group changed.");
    }

    @Override
    public Page<StudentDTO> findAllAsDTO(Pageable pageable) {
        Page<Student> students = studentRepository.findAll(pageable);
        LOGGER.info("Retrieved students. Page: {}, Size: {}, Total count: {}", students.getNumber(), students.getSize(),
                students.getTotalElements());
        return students.map(studentDTOConverter::toStudentDTO);
    }

    @Override
    public StudentDTO findByIdAsDTO(int id) {
        Student student = findByIdOrThrow(id);
        LOGGER.info("Retrieved student with ID: {}", id);
        return studentDTOConverter.toStudentDTO(student);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        findByIdOrThrow(id);
        studentRepository.deleteById(id);
        LOGGER.info("Student was deleted with ID: {}", id);
    }

    @Override
    public List<Student> findByGroupName(String groupName) {
        if (groupRepository.findByName(groupName).isEmpty()) {
            throw new EntityNotFoundException("Group", groupName);
        }
        LOGGER.info("Retrieved students of group: {}", groupName);
        return studentRepository.findByGroupName(groupName);
    }

    private Student findByIdOrThrow(int id) {
        return studentRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    private Group findGroupByIdOrThrow(int id) {
        return groupRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Group", id));
    }

    private void checkIfExistsUser(String email) {
        if (personRepository.findByEmail(email).isPresent()) {
            throw new DuplicateStudentException("Student", email);
        }
    }

    private void ifPasswordMatches(String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            throw new PasswordChangeException("Passwords do not match.");
        }
    }
}
