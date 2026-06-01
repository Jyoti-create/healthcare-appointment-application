package in.jyotirani.HealthcareAppointmentApplication.dto;

import in.jyotirani.HealthcareAppointmentApplication.enums.Specialization;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DoctorProfileRequest {

    @NotNull(message = "Specialization is required")
    private Specialization specialization;

    @NotBlank(message = "License number is required")
    private String licenseNumber;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience seems too high")
    private Integer yearsOfExperience;

    @DecimalMin(value = "0.0", message = "Consultation fee cannot be negative")
    private BigDecimal consultationFee;

    @Size(max = 2000, message = "About section cannot exceed 2000 characters")
    private String about;
}