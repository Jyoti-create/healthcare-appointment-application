package in.jyotirani.HealthcareAppointmentApplication.repository;

import in.jyotirani.HealthcareAppointmentApplication.entity.Doctor;
import in.jyotirani.HealthcareAppointmentApplication.enums.Specialization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    Page<Doctor> findBySpecializationAndIsAvailable(Specialization specialization, boolean isAvailable, Pageable pageable);

    Page<Doctor> findByIsAvailable(boolean isAvailable, Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.isAvailable = true AND " +
            "(LOWER(d.user.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(d.user.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Doctor> searchByName(@Param("name") String name, Pageable pageable);

    @Query("SELECT d FROM Doctor d WHERE d.isAvailable = true AND " +
            "(:specialization IS NULL OR d.specialization = :specialization) AND " +
            "(:name IS NULL OR LOWER(d.user.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(d.user.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Doctor> searchDoctors(@Param("specialization") Specialization specialization,
                               @Param("name") String name,
                               Pageable pageable);
}