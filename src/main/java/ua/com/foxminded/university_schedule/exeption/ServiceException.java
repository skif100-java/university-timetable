package ua.com.foxminded.university_schedule.exeption;

public class ServiceException extends RuntimeException {

    public ServiceException(String errorMassage) {
        super(errorMassage);
    }

    public ServiceException(String errorMassage, Throwable cause) {
        super(errorMassage, cause);
    }

    public ServiceException(Exception e) {
        super(e);
    }
}
