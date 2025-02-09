package ua.com.foxminded.university_schedule.exeption;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entityName, int id) {
        super(String.format("%s with ID %d not found.", entityName, id));
    }

    public EntityNotFoundException(String entityName, int id, Throwable cause) {
        super(String.format("%s with ID %d not found.", entityName, id), cause);
    }
}
