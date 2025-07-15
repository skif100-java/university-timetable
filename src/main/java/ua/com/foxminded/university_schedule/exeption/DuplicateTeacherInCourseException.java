package ua.com.foxminded.university_schedule.exeption;

public class DuplicateTeacherInCourseException extends RuntimeException {

    public DuplicateTeacherInCourseException(String message) {
        super(message);
    }
}
