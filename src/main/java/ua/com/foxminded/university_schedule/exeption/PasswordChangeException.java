package ua.com.foxminded.university_schedule.exeption;

public class PasswordChangeException extends RuntimeException {

    public PasswordChangeException(String message) {
        super(message);
    }
}
