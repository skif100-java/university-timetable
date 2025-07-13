package ua.com.foxminded.university_schedule.dto.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassroomDtoForm {

    private int id;

    @NotBlank(message = "Classroom name is require")
    private String name;

    @NotNull
    private int floor;
}
