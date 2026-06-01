package in.jyotirani.HealthcareAppointmentApplication.controller;

import in.jyotirani.HealthcareAppointmentApplication.dto.ApiResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.PatientResponse;
import in.jyotirani.HealthcareAppointmentApplication.service.AppointmentService;
import in.jyotirani.HealthcareAppointmentApplication.service.DoctorService;
import in.jyotirani.HealthcareAppointmentApplication.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin-only management endpoints")
public class AdminController {

    private final DoctorService doctorService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    // ─── Doctor Management ────────────────────────────────────────

    @GetMapping("/doctors")
    @Operation(summary = "Get all doctors (including unavailable)")
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> getAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<DoctorResponse> doctors = doctorService.getAllAvailableDoctors(pageable);
        return ResponseEntity.ok(ApiResponse.success(doctors, "Doctors fetched successfully"));
    }

    @PatchMapping("/doctors/{id}/availability")
    @Operation(summary = "Toggle doctor availability (Admin override)")
    public ResponseEntity<ApiResponse<Void>> toggleDoctorAvailability(
            @PathVariable Long id,
            @RequestParam boolean isAvailable) {

        DoctorResponse doctor = doctorService.getDoctorById(id);
        doctorService.updateAvailability(isAvailable, doctor.getEmail());
        return ResponseEntity.ok(ApiResponse.success(null,
                "Doctor availability updated to: " + isAvailable));
    }

    // ─── Patient Management ───────────────────────────────────────

    @GetMapping("/patients/{id}")
    @Operation(summary = "Get patient details by ID")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatient(@PathVariable Long id) {
        PatientResponse patient = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(patient, "Patient fetched successfully"));
    }

    // ─── Appointment Management ───────────────────────────────────

    @GetMapping("/appointments/{id}")
    @Operation(summary = "Get any appointment by ID")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        AppointmentResponse response = appointmentService.getAppointmentById(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment fetched successfully"));
    }

    @PatchMapping("/appointments/{id}/cancel")
    @Operation(summary = "Cancel any appointment (Admin override)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Cancelled by admin") String reason,
            Authentication authentication) {

        AppointmentResponse response = appointmentService
                .cancelAppointment(id, reason, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment cancelled successfully"));
    }
}