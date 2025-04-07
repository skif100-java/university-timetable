package ua.com.foxminded.university_schedule.dto;


import lombok.Data;

import java.util.List;

@Data
public class FacultyDTO {

    private int id;
    private String name;
    private List<GroupDTO> groupsDTO;
}
