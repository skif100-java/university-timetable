package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.ClassroomDTO;
import ua.com.foxminded.university_schedule.dto.form.ClassroomDtoForm;

@Service
public interface ClassroomService {

    void save(ClassroomDTO classroomDTO);

    ClassroomDTO findByIdAsDTO(int id);

    void deleteById(int id);

    @Transactional
    void saveNewClassroom(ClassroomDtoForm classroomDtoForm);

    @Transactional
    void update(ClassroomDtoForm classroomDtoForm);

    Page<ClassroomDTO> findAllAsDTO(Pageable pageable);
}
