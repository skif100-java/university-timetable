package ua.com.foxminded.university_schedule.exeption;

public class DuplicateGroupInCourseException extends RuntimeException {
    public DuplicateGroupInCourseException(String message) {
        super(message);
    }
}
