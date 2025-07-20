package ua.com.foxminded.university_schedule.dto.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FacultyGroupForm {

    @NotNull
    private int facultyId;

    @NotNull
    private int groupId;
}
