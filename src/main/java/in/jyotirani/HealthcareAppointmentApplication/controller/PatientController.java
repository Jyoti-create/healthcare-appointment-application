package in.jyotirani.HealthcareAppointmentApplication.controller;

import in.jyotirani.HealthcareAppointmentApplication.dto.ApiResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.PatientResponse;
import in.jyotirani.HealthcareAppointmentApplication.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(name = "Patient", description = "Patient profile management endpoints")
public class PatientController {

    private final PatientService patientService;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get logged-in patient's profile")
    public ResponseEntity<ApiResponse<PatientResponse>> getMyProfile(Authentication authentication) {
        PatientResponse response = patientService.getPatientProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Profile fetched successfully"));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Update patient profile")
    public ResponseEntity<ApiResponse<PatientResponse>> updateProfile(
            @RequestBody PatientResponse request,
            Authentication authentication) {

        PatientResponse response = patientService.updatePatientProfile(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"));
    }

    // Admin only
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get patient by ID (Admin only)")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatientById(@PathVariable Long id) {
        PatientResponse response = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Patient fetched successfully"));
    }
}