package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.dto.form.FacultyDtoForm;
import ua.com.foxminded.university_schedule.dto.form.FacultyGroupForm;

@Service
public interface FacultyService {

    @Transactional
    void saveNewFaculty(FacultyDtoForm facultyDtoForm);

    @Transactional
    void update(FacultyDtoForm facultyDtoForm);

    public Page<FacultyDTO> findAllAsDTO(Pageable pageable);

    void save(FacultyDTO facultyDTO);

    FacultyDTO findByIdAsDTO(int id);

    @Transactional
    void addGroup(FacultyGroupForm facultyGroupForm);

    @Transactional
    void removeGroup(FacultyGroupForm facultyGroupForm);

    void deleteById(int id);
}
