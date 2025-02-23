package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.GroupDTO;

import java.util.List;

@Service
public interface GroupService {

    public List<GroupDTO> findAllAsDTO();
}
