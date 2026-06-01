package in.jyotirani.HealthcareAppointmentApplication.controller;

import in.jyotirani.HealthcareAppointmentApplication.dto.ApiResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.ReviewRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.ReviewResponse;
import in.jyotirani.HealthcareAppointmentApplication.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Review", description = "Doctor review and rating endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Add a review for a completed appointment")
    public ResponseEntity<ApiResponse<ReviewResponse>> addReview(
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication) {

        ReviewResponse response = reviewService.addReview(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Review added successfully"));
    }

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get all reviews for a specific doctor")
    public ResponseEntity<ApiResponse<Page<ReviewResponse>>> getDoctorReviews(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ReviewResponse> reviews = reviewService.getDoctorReviews(doctorId, pageable);
        return ResponseEntity.ok(ApiResponse.success(reviews, "Reviews fetched successfully"));
    }
}