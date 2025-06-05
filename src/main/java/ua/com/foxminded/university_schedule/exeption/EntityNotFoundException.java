package ua.com.foxminded.university_schedule.exeption;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String entityName, int id) {
        super(String.format("%s with ID %d not found.", entityName, id));
    }

    public EntityNotFoundException(String entityName, String uniqueField) {
        super(String.format("%s with %s not found.", entityName, uniqueField));
    }
}
