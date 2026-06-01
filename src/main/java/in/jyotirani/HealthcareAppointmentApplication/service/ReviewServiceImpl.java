package in.jyotirani.HealthcareAppointmentApplication.service;


import in.jyotirani.HealthcareAppointmentApplication.dto.ReviewRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.ReviewResponse;
import in.jyotirani.HealthcareAppointmentApplication.entity.*;
import in.jyotirani.HealthcareAppointmentApplication.enums.AppointmentStatus;
import in.jyotirani.HealthcareAppointmentApplication.repository.*;
import in.jyotirani.HealthcareAppointmentApplication.security.DuplicateResourceException;
import in.jyotirani.HealthcareAppointmentApplication.security.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    @Override
    @Transactional
    public ReviewResponse addReview(ReviewRequest request, String patientEmail) {
        User user = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Patient patient = patientRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));

        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        // Only completed appointments can be reviewed
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException("You can only review completed appointments");
        }

        // Check appointment belongs to this patient
        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new IllegalArgumentException("You can only review your own appointments");
        }

        // Check if already reviewed
        if (reviewRepository.existsByAppointmentId(appointment.getId())) {
            throw new DuplicateResourceException("You have already reviewed this appointment");
        }

        Review review = Review.builder()
                .appointment(appointment)
                .doctor(appointment.getDoctor())
                .patient(patient)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);

        // Update doctor's average rating
        updateDoctorRating(appointment.getDoctor());

        return mapToResponse(review);
    }

    @Override
    public Page<ReviewResponse> getDoctorReviews(Long doctorId, Pageable pageable) {
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        return reviewRepository.findByDoctorId(doctorId, pageable)
                .map(this::mapToResponse);
    }

    private void updateDoctorRating(Doctor doctor) {
        Double avgRating = reviewRepository.findAverageRatingByDoctorId(doctor.getId());
        long totalReviews = reviewRepository.findByDoctorId(doctor.getId(), Pageable.unpaged()).getTotalElements();

        doctor.setAverageRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        doctor.setTotalReviews((int) totalReviews);
        doctorRepository.save(doctor);

        log.info("Updated rating for doctor {}: {} ({} reviews)",
                doctor.getUser().getFullName(), doctor.getAverageRating(), doctor.getTotalReviews());
    }

    private ReviewResponse mapToResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .appointmentId(review.getAppointment().getId())
                .doctorId(review.getDoctor().getId())
                .doctorName(review.getDoctor().getUser().getFullName())
                .patientId(review.getPatient().getId())
                .patientName(review.getPatient().getUser().getFullName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}