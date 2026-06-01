package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.entity.Appointment;
import in.jyotirani.HealthcareAppointmentApplication.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentReminderScheduler {

    private final AppointmentRepository appointmentRepository;
    private final EmailService emailService;

    // Runs every day at 9:00 AM — sends reminders for tomorrow's appointments
    @Scheduled(cron = "0 0 9 * * *")
    public void sendAppointmentReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Appointment> appointments = appointmentRepository.findConfirmedAppointmentsForDate(tomorrow);

        log.info("Sending reminders for {} appointments scheduled on {}", appointments.size(), tomorrow);

        appointments.forEach(appointment -> {
            try {
                emailService.sendReminderEmail(appointment);
            } catch (Exception e) {
                log.error("Failed to send reminder for appointment {}: {}", appointment.getId(), e.getMessage());
            }
        });
    }
}