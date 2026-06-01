package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.entity.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendAppointmentConfirmationEmail(Appointment appointment) {
        String subject = "Appointment Booking Confirmation - Healthcare System";
        String patientEmail = appointment.getPatient().getUser().getEmail();
        String body = buildConfirmationBody(appointment);
        sendEmail(patientEmail, subject, body);
    }

    @Async
    public void sendAppointmentConfirmedEmail(Appointment appointment) {
        String subject = "Your Appointment is Confirmed!";
        String patientEmail = appointment.getPatient().getUser().getEmail();
        String body = String.format(
                "Dear %s,\n\nYour appointment with Dr. %s on %s at %s has been CONFIRMED.\n\n" +
                        "Please arrive 10 minutes early.\n\nHealthcare Team",
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
        );
        sendEmail(patientEmail, subject, body);
    }

    @Async
    public void sendAppointmentCancellationEmail(Appointment appointment) {
        String subject = "Appointment Cancellation Notice";
        String patientEmail = appointment.getPatient().getUser().getEmail();
        String body = String.format(
                "Dear %s,\n\nYour appointment with Dr. %s on %s at %s has been CANCELLED.\n" +
                        "Reason: %s\n\nPlease rebook if needed.\n\nHealthcare Team",
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getCancellationReason() != null ? appointment.getCancellationReason() : "Not specified"
        );
        sendEmail(patientEmail, subject, body);
    }

    @Async
    public void sendReminderEmail(Appointment appointment) {
        String subject = "Appointment Reminder - Tomorrow";
        String patientEmail = appointment.getPatient().getUser().getEmail();
        String body = String.format(
                "Dear %s,\n\nThis is a reminder for your appointment:\n\n" +
                        "Doctor: Dr. %s\nSpecialization: %s\nDate: %s\nTime: %s\n\n" +
                        "Please be on time.\n\nHealthcare Team",
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getDoctor().getSpecialization(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
        );
        sendEmail(patientEmail, subject, body);
    }

    private String buildConfirmationBody(Appointment appointment) {
        return String.format(
                "Dear %s,\n\nYour appointment has been successfully booked.\n\n" +
                        "Appointment Details:\n" +
                        "===================\n" +
                        "Doctor: Dr. %s\n" +
                        "Specialization: %s\n" +
                        "Date: %s\n" +
                        "Time: %s\n" +
                        "Reason: %s\n" +
                        "Status: PENDING (awaiting doctor confirmation)\n\n" +
                        "You will receive another email once the appointment is confirmed.\n\n" +
                        "Thank you,\nHealthcare Team",
                appointment.getPatient().getUser().getFullName(),
                appointment.getDoctor().getUser().getFullName(),
                appointment.getDoctor().getSpecialization(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getReasonForVisit()
        );
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}