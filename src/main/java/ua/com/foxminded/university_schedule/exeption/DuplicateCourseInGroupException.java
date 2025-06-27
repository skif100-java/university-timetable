package ua.com.foxminded.university_schedule.exeption;

public class DuplicateCourseInGroupException extends RuntimeException {
    public DuplicateCourseInGroupException(String message) {
        super(message);
    }
}
