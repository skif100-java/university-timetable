package ua.com.foxminded.university_schedule.exeption;

public class DuplicateStudentInGroupException extends RuntimeException {
    public DuplicateStudentInGroupException(String message) {
        super(message);
    }
}
