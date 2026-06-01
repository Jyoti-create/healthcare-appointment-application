package in.jyotirani.HealthcareAppointmentApplication.security;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}