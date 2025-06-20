package ua.com.foxminded.university_schedule.exeption;

public class GroupExistsException extends RuntimeException {
    public GroupExistsException(String message, String entityName) {
        super(String.format("%s with %s already exists.", message, entityName));
    }
}
