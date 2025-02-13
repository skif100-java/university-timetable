package ua.com.foxminded.university_schedule.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.convert.StudentDTOConverter;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.repository.StudentRepository;
import ua.com.foxminded.university_schedule.service.StudentService;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final StudentDTOConverter studentDTOConverter;

    public StudentServiceImpl(StudentRepository studentRepository, StudentDTOConverter studentDTOConverter) {
        this.studentRepository = studentRepository;
        this.studentDTOConverter = studentDTOConverter;
    }


    private List<Student> findAll() {
        List<Student> students = studentRepository.findAll();
        LOGGER.info("Retrieved all students. Total count: {}", students.size());
        return students;
    }

    @Override
    public List<StudentDTO> getAllStudentsDTO() {
        return studentDTOConverter.convertListToDTOS(findAll());
    }
    @Override
    public List<Student> getAllStudents() {
        return findAll();
    }
}
