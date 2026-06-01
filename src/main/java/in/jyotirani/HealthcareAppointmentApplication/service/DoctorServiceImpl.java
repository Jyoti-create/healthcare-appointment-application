package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorProfileRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorScheduleRequest;
import in.jyotirani.HealthcareAppointmentApplication.entity.Doctor;
import in.jyotirani.HealthcareAppointmentApplication.entity.DoctorSchedule;
import in.jyotirani.HealthcareAppointmentApplication.entity.User;
import in.jyotirani.HealthcareAppointmentApplication.enums.Specialization;
import in.jyotirani.HealthcareAppointmentApplication.repository.DoctorRepository;
import in.jyotirani.HealthcareAppointmentApplication.repository.DoctorScheduleRepository;
import in.jyotirani.HealthcareAppointmentApplication.repository.UserRepository;
import in.jyotirani.HealthcareAppointmentApplication.security.DuplicateResourceException;
import in.jyotirani.HealthcareAppointmentApplication.security.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    @CacheEvict(value = "doctors", allEntries = true)
    public DoctorResponse createOrUpdateProfile(DoctorProfileRequest request, String doctorEmail) {
        User user = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if license number is taken by another doctor
        doctorRepository.findByLicenseNumber(request.getLicenseNumber())
                .ifPresent(existing -> {
                    if (!existing.getUser().getId().equals(user.getId())) {
                        throw new DuplicateResourceException("License number already registered");
                    }
                });

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseGet(() -> Doctor.builder().user(user).build());

        doctor.setSpecialization(request.getSpecialization());
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setYearsOfExperience(request.getYearsOfExperience());
        doctor.setConsultationFee(request.getConsultationFee());
        doctor.setAbout(request.getAbout());

        doctorRepository.save(doctor);

        return mapToResponse(doctor);
    }

    @Override
    @Cacheable(value = "doctors", key = "#id")
    public DoctorResponse getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return mapToResponse(doctor);
    }

    @Override
    public Page<DoctorResponse> searchDoctors(Specialization specialization, String name, Pageable pageable) {
        return doctorRepository.searchDoctors(specialization, name, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Cacheable(value = "availableDoctors")
    public Page<DoctorResponse> getAllAvailableDoctors(Pageable pageable) {
        return doctorRepository.findByIsAvailable(true, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void addSchedule(DoctorScheduleRequest request, String doctorEmail) {
        User user = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        if (request.getEndTime().isBefore(request.getStartTime()) ||
                request.getEndTime().equals(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        // If schedule for this day already exists, update it
        scheduleRepository.findByDoctorIdAndDayOfWeek(doctor.getId(), request.getDayOfWeek())
                .ifPresentOrElse(
                        existing -> {
                            existing.setStartTime(request.getStartTime());
                            existing.setEndTime(request.getEndTime());
                            existing.setSlotDurationMinutes(request.getSlotDurationMinutes());
                            existing.setActive(true);
                            scheduleRepository.save(existing);
                        },
                        () -> {
                            DoctorSchedule schedule = DoctorSchedule.builder()
                                    .doctor(doctor)
                                    .dayOfWeek(request.getDayOfWeek())
                                    .startTime(request.getStartTime())
                                    .endTime(request.getEndTime())
                                    .slotDurationMinutes(request.getSlotDurationMinutes())
                                    .build();
                            scheduleRepository.save(schedule);
                        }
                );
    }

    @Override
    @Transactional
    @CacheEvict(value = {"doctors", "availableDoctors"}, allEntries = true)
    public void updateAvailability(boolean isAvailable, String doctorEmail) {
        User user = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        doctor.setAvailable(isAvailable);
        doctorRepository.save(doctor);
    }

    private DoctorResponse mapToResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .userId(doctor.getUser().getId())
                .firstName(doctor.getUser().getFirstName())
                .lastName(doctor.getUser().getLastName())
                .email(doctor.getUser().getEmail())
                .phoneNumber(doctor.getUser().getPhoneNumber())
                .specialization(doctor.getSpecialization())
                .licenseNumber(doctor.getLicenseNumber())
                .yearsOfExperience(doctor.getYearsOfExperience())
                .consultationFee(doctor.getConsultationFee())
                .about(doctor.getAbout())
                .averageRating(doctor.getAverageRating())
                .totalReviews(doctor.getTotalReviews())
                .isAvailable(doctor.isAvailable())
                .createdAt(doctor.getCreatedAt())
                .build();
    }
}