package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.TimeSlotResponse;
import in.jyotirani.HealthcareAppointmentApplication.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {
    AppointmentResponse bookAppointment(AppointmentRequest request, String patientEmail);
    AppointmentResponse getAppointmentById(Long id, String userEmail);
    Page<AppointmentResponse> getPatientAppointments(String patientEmail, AppointmentStatus status, Pageable pageable);
    Page<AppointmentResponse> getDoctorAppointments(String doctorEmail, AppointmentStatus status, Pageable pageable);
    AppointmentResponse cancelAppointment(Long id, String reason, String userEmail);
    AppointmentResponse confirmAppointment(Long id, String doctorEmail);
    AppointmentResponse completeAppointment(Long id, String doctorNotes, String prescription, String doctorEmail);
    List<TimeSlotResponse> getAvailableSlots(Long doctorId, LocalDate date);
}