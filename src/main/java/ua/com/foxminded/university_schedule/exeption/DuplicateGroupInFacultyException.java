package ua.com.foxminded.university_schedule.exeption;

public class DuplicateGroupInFacultyException extends RuntimeException {
    public DuplicateGroupInFacultyException(String message) {
        super(message);
    }
}
