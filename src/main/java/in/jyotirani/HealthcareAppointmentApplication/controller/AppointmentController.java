package in.jyotirani.HealthcareAppointmentApplication.controller;

import in.jyotirani.HealthcareAppointmentApplication.dto.ApiResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.AppointmentResponse;
import in.jyotirani.HealthcareAppointmentApplication.enums.AppointmentStatus;
import in.jyotirani.HealthcareAppointmentApplication.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointment", description = "Appointment booking and management endpoints")
public class AppointmentController {

    private final AppointmentService appointmentService;

    // ─── Patient Endpoints ────────────────────────────────────────

    @PostMapping("/book")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Book a new appointment with a doctor")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        AppointmentResponse response = appointmentService.bookAppointment(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Appointment booked successfully"));
    }

    @GetMapping("/my-appointments")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get all appointments for logged-in patient")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getMyAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("appointmentDate").descending());
        Page<AppointmentResponse> appointments = appointmentService
                .getPatientAppointments(authentication.getName(), status, pageable);
        return ResponseEntity.ok(ApiResponse.success(appointments, "Appointments fetched successfully"));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @Operation(summary = "Cancel an appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "Cancelled by user") String reason,
            Authentication authentication) {

        AppointmentResponse response = appointmentService.cancelAppointment(id, reason, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment cancelled successfully"));
    }

    // ─── Doctor Endpoints ─────────────────────────────────────────

    @GetMapping("/doctor-appointments")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get all appointments for logged-in doctor")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> getDoctorAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("appointmentDate").descending());
        Page<AppointmentResponse> appointments = appointmentService
                .getDoctorAppointments(authentication.getName(), status, pageable);
        return ResponseEntity.ok(ApiResponse.success(appointments, "Appointments fetched successfully"));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Confirm a pending appointment")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirmAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        AppointmentResponse response = appointmentService.confirmAppointment(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment confirmed successfully"));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mark appointment as completed and add prescription/notes")
    public ResponseEntity<ApiResponse<AppointmentResponse>> completeAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String doctorNotes,
            @RequestParam(required = false) String prescription,
            Authentication authentication) {

        AppointmentResponse response = appointmentService
                .completeAppointment(id, doctorNotes, prescription, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment completed successfully"));
    }

    // ─── Common Endpoints ─────────────────────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'ADMIN')")
    @Operation(summary = "Get appointment details by ID")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointmentById(
            @PathVariable Long id,
            Authentication authentication) {

        AppointmentResponse response = appointmentService.getAppointmentById(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Appointment fetched successfully"));
    }
}