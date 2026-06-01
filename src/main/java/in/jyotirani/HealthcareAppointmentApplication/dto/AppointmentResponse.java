package in.jyotirani.HealthcareAppointmentApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.jyotirani.HealthcareAppointmentApplication.enums.AppointmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String specialization;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private AppointmentStatus status;
    private String reasonForVisit;
    private String symptoms;
    private String doctorNotes;
    private String prescription;
    private String cancellationReason;
    private LocalDateTime createdAt;
}