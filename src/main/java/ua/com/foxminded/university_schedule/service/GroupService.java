package ua.com.foxminded.university_schedule.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.GroupDTO;

import java.util.Optional;


@Service
public interface GroupService {

    void save(GroupDTO groupDTO);

    Optional<GroupDTO> findByIdAsDTO(int id);

    Page<GroupDTO> findAllAsDTO(Pageable pageable);
}
