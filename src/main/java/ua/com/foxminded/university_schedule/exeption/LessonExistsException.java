package ua.com.foxminded.university_schedule.exeption;

public class LessonExistsException extends RuntimeException {
    public LessonExistsException(String message, String entityName) {
        super(String.format("%s with %s already exists.", message, entityName));
    }
}
