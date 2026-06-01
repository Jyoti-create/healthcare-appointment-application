package in.jyotirani.HealthcareAppointmentApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.jyotirani.HealthcareAppointmentApplication.enums.Specialization;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Specialization specialization;
    private String licenseNumber;
    private Integer yearsOfExperience;
    private BigDecimal consultationFee;
    private String about;
    private Double averageRating;
    private Integer totalReviews;
    private boolean isAvailable;
    private LocalDateTime createdAt;
}