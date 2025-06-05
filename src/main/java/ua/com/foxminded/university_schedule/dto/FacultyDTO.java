package ua.com.foxminded.university_schedule.dto;


import lombok.*;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FacultyDTO {

    private int id;
    private String name;
    private List<GroupDTO> groupsDTO;
}
