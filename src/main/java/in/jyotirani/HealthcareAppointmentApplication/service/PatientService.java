package in.jyotirani.HealthcareAppointmentApplication.service;

import in.jyotirani.HealthcareAppointmentApplication.dto.PatientResponse;

public interface PatientService {
    PatientResponse getPatientProfile(String email);
    PatientResponse updatePatientProfile(PatientResponse request, String email);
    PatientResponse getPatientById(Long id);
}