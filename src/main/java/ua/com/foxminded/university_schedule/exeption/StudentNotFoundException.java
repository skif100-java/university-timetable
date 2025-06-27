package ua.com.foxminded.university_schedule.exeption;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String message) {
        super(message);
    }

    public StudentNotFoundException(String entityName, String uniqueField) {
        super(String.format("%s with %s not found.", entityName, uniqueField));
    }
}
