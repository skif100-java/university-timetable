package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.StudentDTO;
import ua.com.foxminded.university_schedule.model.Student;

import java.util.List;

@Service
public interface StudentService {

    void save(StudentDTO studentDTO);

    Page<StudentDTO> findAllAsDTO(Pageable pageable);

    StudentDTO findByIdAsDTO(int id);

    void deleteById(int id);

    List<Student> findByGroupName(String groupName);
}
