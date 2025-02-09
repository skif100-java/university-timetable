package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;

@Service
public interface TeacherService {

    List<Teacher> findAll();
}
