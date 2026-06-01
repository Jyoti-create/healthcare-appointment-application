package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.TimeSlotResponse;
import in.jyotirani.HealthcareAppointmentApplication.entity.*;
import in.jyotirani.HealthcareAppointmentApplication.enums.AppointmentStatus;
import in.jyotirani.HealthcareAppointmentApplication.repository.*;
import in.jyotirani.HealthcareAppointmentApplication.security.ResourceNotFoundException;
import in.jyotirani.HealthcareAppointmentApplication.security.SlotNotAvailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request, String patientEmail) {
        User patientUser = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        Patient patient = patientRepository.findByUserId(patientUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + request.getDoctorId()));

        if (!doctor.isAvailable()) {
            throw new SlotNotAvailableException("Doctor is currently not available for appointments");
        }

        // Check if appointment date is in the past
        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book appointment in the past");
        }

        // Check slot conflict
        boolean slotTaken = appointmentRepository
                .existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        doctor.getId(),
                        request.getAppointmentDate(),
                        request.getAppointmentTime(),
                        AppointmentStatus.CANCELLED
                );

        if (slotTaken) {
            throw new SlotNotAvailableException("This time slot is already booked. Please choose another time.");
        }

        // Validate slot is within doctor's schedule
        validateSlotWithinSchedule(doctor, request.getAppointmentDate(), request.getAppointmentTime());

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .reasonForVisit(request.getReasonForVisit())
                .symptoms(request.getSymptoms())
                .status(AppointmentStatus.PENDING)
                .build();

        appointmentRepository.save(appointment);

        // Send confirmation email async
        emailService.sendAppointmentConfirmationEmail(appointment);

        log.info("Appointment booked: Patient {} with Doctor {} on {} at {}",
                patientEmail, doctor.getUser().getEmail(),
                request.getAppointmentDate(), request.getAppointmentTime());

        return mapToResponse(appointment);
    }

    @Override
    public AppointmentResponse getAppointmentById(Long id, String userEmail) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return mapToResponse(appointment);
    }

    @Override
    public Page<AppointmentResponse> getPatientAppointments(String patientEmail, AppointmentStatus status, Pageable pageable) {
        User user = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        Page<Appointment> appointments = (status != null)
                ? appointmentRepository.findByPatientIdAndStatus(patient.getId(), status, pageable)
                : appointmentRepository.findByPatientId(patient.getId(), pageable);

        return appointments.map(this::mapToResponse);
    }

    @Override
    public Page<AppointmentResponse> getDoctorAppointments(String doctorEmail, AppointmentStatus status, Pageable pageable) {
        User user = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        Page<Appointment> appointments = (status != null)
                ? appointmentRepository.findByDoctorIdAndStatus(doctor.getId(), status, pageable)
                : appointmentRepository.findByDoctorId(doctor.getId(), pageable);

        return appointments.map(this::mapToResponse);
    }

    @Override
    @Transactional
    public AppointmentResponse cancelAppointment(Long id, String reason, String userEmail) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException("Cannot cancel a completed appointment");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalArgumentException("Appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(reason);
        appointmentRepository.save(appointment);

        emailService.sendAppointmentCancellationEmail(appointment);

        return mapToResponse(appointment);
    }

    @Override
    @Transactional
    public AppointmentResponse confirmAppointment(Long id, String doctorEmail) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new IllegalArgumentException("Only pending appointments can be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointmentRepository.save(appointment);

        emailService.sendAppointmentConfirmedEmail(appointment);

        return mapToResponse(appointment);
    }

    @Override
    @Transactional
    public AppointmentResponse completeAppointment(Long id, String doctorNotes, String prescription, String doctorEmail) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalArgumentException("Only confirmed appointments can be marked as completed");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setDoctorNotes(doctorNotes);
        appointment.setPrescription(prescription);
        appointmentRepository.save(appointment);

        return mapToResponse(appointment);
    }

    @Override
    public List<TimeSlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        // Get doctor's schedule for that day
        Optional<DoctorSchedule> scheduleOpt = scheduleRepository
                .findByDoctorIdAndDayOfWeek(doctorId, date.getDayOfWeek());

        if (scheduleOpt.isEmpty() || !scheduleOpt.get().isActive()) {
            return List.of(); // Doctor doesn't work on that day
        }

        DoctorSchedule schedule = scheduleOpt.get();
        List<Appointment> bookedAppointments = appointmentRepository
                .findByDoctorIdAndAppointmentDate(doctorId, date);

        List<LocalTime> bookedTimes = bookedAppointments.stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(Appointment::getAppointmentTime)
                .toList();

        // Generate all slots
        List<TimeSlotResponse> slots = new ArrayList<>();
        LocalTime current = schedule.getStartTime();
        int duration = schedule.getSlotDurationMinutes();

        while (current.plusMinutes(duration).isBefore(schedule.getEndTime())
                || current.plusMinutes(duration).equals(schedule.getEndTime())) {
            boolean available = !bookedTimes.contains(current);
            // Past slots on today's date are not available
            if (date.equals(LocalDate.now()) && current.isBefore(LocalTime.now())) {
                available = false;
            }
            slots.add(new TimeSlotResponse(current, current.plusMinutes(duration), available));
            current = current.plusMinutes(duration);
        }

        return slots;
    }

    private void validateSlotWithinSchedule(Doctor doctor, LocalDate date, LocalTime time) {
        Optional<DoctorSchedule> scheduleOpt = scheduleRepository
                .findByDoctorIdAndDayOfWeek(doctor.getId(), date.getDayOfWeek());

        if (scheduleOpt.isEmpty() || !scheduleOpt.get().isActive()) {
            throw new SlotNotAvailableException("Doctor does not have a schedule for " + date.getDayOfWeek());
        }

        DoctorSchedule schedule = scheduleOpt.get();
        if (time.isBefore(schedule.getStartTime()) || time.isAfter(schedule.getEndTime())) {
            throw new SlotNotAvailableException("Requested time is outside doctor's working hours");
        }
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .patientName(appointment.getPatient().getUser().getFullName())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(appointment.getDoctor().getUser().getFullName())
                .specialization(appointment.getDoctor().getSpecialization().name())
                .appointmentDate(appointment.getAppointmentDate())
                .appointmentTime(appointment.getAppointmentTime())
                .status(appointment.getStatus())
                .reasonForVisit(appointment.getReasonForVisit())
                .symptoms(appointment.getSymptoms())
                .doctorNotes(appointment.getDoctorNotes())
                .prescription(appointment.getPrescription())
                .cancellationReason(appointment.getCancellationReason())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}