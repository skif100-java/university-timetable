package ua.com.foxminded.university_schedule.exeption;

public class DuplicateStudentException extends RuntimeException {
    public DuplicateStudentException(String message, String entityName) {
        super(String.format("%s with %s already exists.", message, entityName));
    }
}
