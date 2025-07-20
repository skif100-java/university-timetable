package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.TeacherDTO;
import ua.com.foxminded.university_schedule.dto.TeacherRegisterDTO;
import ua.com.foxminded.university_schedule.model.Teacher;

import java.util.List;

@Service
public interface TeacherService {

    @Transactional
    void update(TeacherDTO teacherDTO);

    @Transactional
    void saveNewTeacher(TeacherRegisterDTO teacherRegisterDTO);

    Page<TeacherDTO> findAllAsDTO(Pageable pageable);

    void save(TeacherDTO teacherDTO);

    @Transactional
    void deleteById(int id);

    List<TeacherDTO> findAllAsDTO();

    TeacherDTO findByIdAsDTO(int id);

    Teacher findByEmail(String email);
}
