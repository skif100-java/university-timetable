package ua.com.foxminded.university_schedule.service;

import org.springframework.stereotype.Service;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.model.Group;

import java.util.List;

@Service
public interface GroupService {

    public List<Group> getAll();

    public List<GroupDTO> getAllAsDTO();
}
