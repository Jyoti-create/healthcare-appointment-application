package in.jyotirani.HealthcareAppointmentApplication.security;

public class SlotNotAvailableException extends RuntimeException {
    public SlotNotAvailableException(String message) {
        super(message);
    }
}