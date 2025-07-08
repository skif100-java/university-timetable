package ua.com.foxminded.university_schedule.dto.form;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangePasswordForm {

    @NotNull
    private int id;

    @NotNull
    private String oldPassword;

    @NotNull
    private String newPassword;

    @NotNull
    private String confirmPassword;
}
