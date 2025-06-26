package ua.com.foxminded.university_schedule.dto.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseTeacherForm {

    @NotNull
    private int courseId;

    @NotNull
    private int teacherId;
}
