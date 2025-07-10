package ua.com.foxminded.university_schedule.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherRegisterDTO {

    @NotBlank(message = "First name is require")
    @Size(max = 255)
    private String firstName;

    @NotBlank(message = "Last name is require")
    @Size(max = 255)
    private String lastName;

    @Email(message = "Enter a valid email")
    @NotBlank(message = "Email is require")
    @Size(max = 255)
    private String email;

    @NotBlank(message = "Role is require")
    @Size(max = 20)
    private String role;

    @NotBlank(message = "Degree is require")
    @Size(max = 255)
    private String degree;

    @NotBlank(message = "User password must not be blank")
    @Size(min = 4, max = 25)
    private String password;

    @NotBlank(message = "User password must not be blank")
    @Size(min = 4, max = 25)
    private String confirmPassword;
}
