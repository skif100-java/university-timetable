package ua.com.foxminded.university_schedule.exeption;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entityName, int id) {
        super(String.format("%s with ID %d not found.", entityName, id));
    }
}
