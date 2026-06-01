package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.AuthResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.LoginRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
}