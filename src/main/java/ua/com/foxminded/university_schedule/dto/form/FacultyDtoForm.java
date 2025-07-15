package ua.com.foxminded.university_schedule.dto.form;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FacultyDtoForm {

    private int id;

    @NotBlank(message = "Faculty name is require")
    private String name;
}
