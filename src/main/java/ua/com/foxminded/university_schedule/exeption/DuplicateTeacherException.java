package ua.com.foxminded.university_schedule.exeption;

public class DuplicateTeacherException extends RuntimeException {
    public DuplicateTeacherException( String entityName, String message) {
        super(String.format("%s with %s already exists.", entityName, message));
    }
}