package in.jyotirani.HealthcareAppointmentApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.jyotirani.HealthcareAppointmentApplication.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Role role;
    private boolean isActive;
    private LocalDateTime createdAt;
}
