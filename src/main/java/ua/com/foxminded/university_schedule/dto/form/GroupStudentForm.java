package ua.com.foxminded.university_schedule.dto.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GroupStudentForm {

    @NotNull
    private int groupId;

    private Integer studentId;

    @Email

    private String studentEmail;
}
