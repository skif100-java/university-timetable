package ua.com.foxminded.university_schedule.exeption;

public class FacultyExistsException extends RuntimeException {
    public FacultyExistsException(String message, String entityName) {
        super(String.format("%s with %s already exists.", message, entityName));
    }
}
