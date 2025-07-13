package ua.com.foxminded.university_schedule.exeption;

public class DuplicateClassroomException extends RuntimeException {
    public DuplicateClassroomException(String message, String entityName) {
        super(String.format("%s with %s already exists.", message, entityName));
    }
}
