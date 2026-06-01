package in.jyotirani.HealthcareAppointmentApplication.controller;

import in.jyotirani.HealthcareAppointmentApplication.dto.*;
import in.jyotirani.HealthcareAppointmentApplication.enums.Specialization;
import in.jyotirani.HealthcareAppointmentApplication.service.AppointmentService;
import in.jyotirani.HealthcareAppointmentApplication.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctor", description = "Doctor profile, schedule and search endpoints")
public class DoctorController {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    // ─── Public Endpoints ─────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get all available doctors with pagination")
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> getAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "averageRating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<DoctorResponse> doctors = doctorService.getAllAvailableDoctors(pageable);
        return ResponseEntity.ok(ApiResponse.success(doctors, "Doctors fetched successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get doctor by ID")
    public ResponseEntity<ApiResponse<DoctorResponse>> getDoctorById(@PathVariable Long id) {
        DoctorResponse doctor = doctorService.getDoctorById(id);
        return ResponseEntity.ok(ApiResponse.success(doctor, "Doctor fetched successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search doctors by name or specialization")
    public ResponseEntity<ApiResponse<Page<DoctorResponse>>> searchDoctors(
            @RequestParam(required = false) Specialization specialization,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<DoctorResponse> doctors = doctorService.searchDoctors(specialization, name, pageable);
        return ResponseEntity.ok(ApiResponse.success(doctors, "Search results fetched successfully"));
    }

    @GetMapping("/{doctorId}/slots")
    @Operation(summary = "Get available time slots for a doctor on a specific date")
    public ResponseEntity<ApiResponse<List<TimeSlotResponse>>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<TimeSlotResponse> slots = appointmentService.getAvailableSlots(doctorId, date);
        return ResponseEntity.ok(ApiResponse.success(slots, "Available slots fetched successfully"));
    }

    // ─── Doctor Only Endpoints ────────────────────────────────────

    @PostMapping("/profile")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Create or update doctor profile")
    public ResponseEntity<ApiResponse<DoctorResponse>> createOrUpdateProfile(
            @Valid @RequestBody DoctorProfileRequest request,
            Authentication authentication) {

        DoctorResponse doctor = doctorService.createOrUpdateProfile(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(doctor, "Doctor profile updated successfully"));
    }

    @PostMapping("/schedule")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Add or update doctor's weekly schedule for a specific day")
    public ResponseEntity<ApiResponse<Void>> addSchedule(
            @Valid @RequestBody DoctorScheduleRequest request,
            Authentication authentication) {

        doctorService.addSchedule(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(null, "Schedule updated successfully"));
    }

    @PatchMapping("/availability")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Toggle doctor availability on/off")
    public ResponseEntity<ApiResponse<Void>> updateAvailability(
            @RequestParam boolean isAvailable,
            Authentication authentication) {

        doctorService.updateAvailability(isAvailable, authentication.getName());
        String message = isAvailable ? "You are now available for appointments"
                : "You are now unavailable for appointments";
        return ResponseEntity.ok(ApiResponse.success(null, message));
    }
}