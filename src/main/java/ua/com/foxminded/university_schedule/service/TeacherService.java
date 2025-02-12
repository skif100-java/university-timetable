package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;
import java.util.Optional;

@Service
public interface TeacherService {

    List<Teacher> findAll();

    List<TeacherDTO> findAllAsDTOS();

    Optional<Teacher> findById(int id);
}
