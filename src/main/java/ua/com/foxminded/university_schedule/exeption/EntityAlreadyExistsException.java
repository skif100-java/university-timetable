package ua.com.foxminded.university_schedule.exeption;

public class EntityAlreadyExistsException extends RuntimeException {

    public EntityAlreadyExistsException(String entityName, String uniqueField) {
        super(String.format("%s with %s already exists.", entityName, uniqueField));
    }

    public EntityAlreadyExistsException(String entityName, String uniqueField, Throwable cause) {
        super(String.format("%s with %s already exists.", entityName, uniqueField), cause);
    }
}
