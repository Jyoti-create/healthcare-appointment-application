package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorProfileRequest;
import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorResponse;
import in.jyotirani.HealthcareAppointmentApplication.dto.DoctorScheduleRequest;
import in.jyotirani.HealthcareAppointmentApplication.enums.Specialization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DoctorService {
    DoctorResponse createOrUpdateProfile(DoctorProfileRequest request, String doctorEmail);
    DoctorResponse getDoctorById(Long id);
    Page<DoctorResponse> searchDoctors(Specialization specialization, String name, Pageable pageable);
    Page<DoctorResponse> getAllAvailableDoctors(Pageable pageable);
    void addSchedule(DoctorScheduleRequest request, String doctorEmail);
    void updateAvailability(boolean isAvailable, String doctorEmail);
}