package ua.com.foxminded.university_schedule.service.impl;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Student;
import ua.com.foxminded.university_schedule.repository.StudentRepository;

import java.util.List;

@Service
public class TeacherServiceImpl {

    private final StudentRepository studentRepository;

    public TeacherServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }
}
