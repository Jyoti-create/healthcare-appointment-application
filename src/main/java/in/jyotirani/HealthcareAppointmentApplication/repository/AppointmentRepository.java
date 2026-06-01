package in.jyotirani.HealthcareAppointmentApplication.repository;

import in.jyotirani.HealthcareAppointmentApplication.entity.Appointment;
import in.jyotirani.HealthcareAppointmentApplication.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);

    Page<Appointment> findByDoctorId(Long doctorId, Pageable pageable);

    Page<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByPatientIdAndStatus(Long patientId, AppointmentStatus status, Pageable pageable);

    List<Appointment> findByDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);

    // Check if slot is already booked
    boolean existsByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
            Long doctorId, LocalDate date, LocalTime time, AppointmentStatus status);

    // Upcoming appointments for reminders
    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate = :date " +
            "AND a.status = 'CONFIRMED' " +
            "ORDER BY a.appointmentTime ASC")
    List<Appointment> findConfirmedAppointmentsForDate(@Param("date") LocalDate date);

    // Today's appointments for a doctor
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId " +
            "AND a.appointmentDate = :today " +
            "AND a.status IN ('CONFIRMED', 'PENDING') " +
            "ORDER BY a.appointmentTime ASC")
    List<Appointment> findTodaysAppointments(@Param("doctorId") Long doctorId,
                                             @Param("today") LocalDate today);

    Optional<Appointment> findByIdAndPatientId(Long id, Long patientId);

    Optional<Appointment> findByIdAndDoctorId(Long id, Long doctorId);
}