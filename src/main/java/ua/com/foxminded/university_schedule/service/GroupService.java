package ua.com.foxminded.university_schedule.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.form.GroupStudentForm;

import java.util.List;

@Service
public interface GroupService {

    @Transactional
    void save(GroupDTO groupDTO);

    @Transactional
    void saveNewGroup(GroupDTO groupDTO);

    @Transactional
    void update(GroupDTO groupDTO);

    GroupDTO findByIdAsDTO(int id);

    List<GroupDTO> findAllAsDTO();

    Page<GroupDTO> findAllAsDTO(Pageable pageable);

    @Transactional
    void deleteById(int id);

    @Transactional
    void aadCourseToGroup(int groupId, int courseId);

    @Transactional
    void removeCourseFromGroup(int groupId, int courseId);

    void addStudentByIdOrEmail(GroupStudentForm form);

    @Transactional
    void removeStudentFromGroup(int groupId, int studentId);
}
