package ua.com.foxminded.university_schedule.dto.form;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GroupCourseForm {
    @NotNull
    private int groupId;
    @NotNull
    private int courseId;
}