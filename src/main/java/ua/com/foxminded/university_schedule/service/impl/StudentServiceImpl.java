package ua.com.foxminded.university_schedule.service.impl;

import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.StudentDTOConverter;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.exeption.EntityAlreadyExistsException;
import ua.com.foxminded.university_schedule.exeption.EntityNotFoundException;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.repository.GroupRepository;
import ua.com.foxminded.university_schedule.repository.StudentRepository;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final StudentDTOConverter studentDTOConverter;
    private final GroupRepository groupRepository;

    public StudentServiceImpl(StudentRepository studentRepository, StudentDTOConverter studentDTOConverter, GroupRepository groupRepository) {
        this.studentRepository = studentRepository;
        this.studentDTOConverter = studentDTOConverter;
        this.groupRepository = groupRepository;
    }

    @Transactional
    @Override
    public void save(StudentDTO studentDTO) {
        Student student = studentDTOConverter.toStudent(studentDTO);
        checkIfExists(student);
        studentRepository.save(student);
        LOGGER.debug("Student was saved");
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

    private void checkIfExists(Student student) {
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new EntityAlreadyExistsException("Student", student.getEmail());
        }
    }
}
