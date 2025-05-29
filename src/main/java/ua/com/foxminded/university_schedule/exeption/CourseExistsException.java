package ua.com.foxminded.university_schedule.exeption;

public class CourseExistsException extends RuntimeException {
    public CourseExistsException(String message, String entityName) {
        super(String.format("%s with %s already exists.", message, entityName));
    }
}
