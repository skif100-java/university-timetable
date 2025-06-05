package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;

@Service
public interface TeacherService {

    Page<TeacherDTO> findAllAsDTO(Pageable pageable);

    void save(TeacherDTO teacherDTO);

    List<TeacherDTO> findAllAsDTO();

    TeacherDTO findByIdAsDTO(int id);

    Teacher findByEmail(String email);

    void checkIfExists(Teacher teacher);
}
