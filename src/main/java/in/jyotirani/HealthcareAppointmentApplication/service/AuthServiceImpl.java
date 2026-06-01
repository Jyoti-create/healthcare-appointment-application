package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.AuthResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.LoginRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.RegisterRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.UserResponse;
import in.jyotirani.HealthcareAppointmentApplication.entity.Doctor;
import in.jyotirani.HealthcareAppointmentApplication.entity.Patient;
import in.jyotirani.HealthcareAppointmentApplication.entity.User;
import in.jyotirani.HealthcareAppointmentApplication.enums.Role;
import in.jyotirani.HealthcareAppointmentApplication.repository.DoctorRepository;
import in.jyotirani.HealthcareAppointmentApplication.repository.PatientRepository;
import in.jyotirani.HealthcareAppointmentApplication.repository.UserRepository;
import in.jyotirani.HealthcareAppointmentApplication.security.DuplicateResourceException;
import in.jyotirani.HealthcareAppointmentApplication.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .isActive(true)
                .build();

        userRepository.save(user);

        // Create role-specific profile
        if (request.getRole() == Role.PATIENT) {
            Patient patient = Patient.builder().user(user).build();
            patientRepository.save(patient);
        } else if (request.getRole() == Role.DOCTOR) {
            // Doctor profile is created separately via /doctors/profile endpoint
            Doctor doctor = Doctor.builder().user(user).build();
            doctorRepository.save(doctor);
        }

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        log.info("New user registered: {} with role {}", user.getEmail(), user.getRole());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        log.info("User logged in: {}", user.getEmail());

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        String userEmail = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String newAccessToken = jwtService.generateToken(user);
        return buildAuthResponse(user, newAccessToken, refreshToken);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .user(userResponse)
                .build();
    }
}