package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.GroupDTO;

import java.util.List;

@Service
public interface GroupService {

    void save(GroupDTO groupDTO);

    GroupDTO findByIdAsDTO(int id);

    List<GroupDTO> findAllAsDTO();

    Page<GroupDTO> findAllAsDTO(Pageable pageable);

    void deleteById(int id);
}
