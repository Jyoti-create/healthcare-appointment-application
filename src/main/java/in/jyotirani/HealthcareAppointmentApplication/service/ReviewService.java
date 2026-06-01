package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.ReviewRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewService {
    ReviewResponse addReview(ReviewRequest request, String patientEmail);
    Page<ReviewResponse> getDoctorReviews(Long doctorId, Pageable pageable);
}