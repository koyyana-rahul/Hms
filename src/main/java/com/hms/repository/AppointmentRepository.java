package com.hms.repository;
import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId, Sort sort);
    List<Appointment> findByDoctorId(Long doctorId, Sort sort);
    List<Appointment> findByStatus(String status, Sort sort);
    
    // Patient-specific queries
    List<Appointment> findByPatientOrderByAppointmentTimeDesc(Patient patient);
    List<Appointment> findByPatient(Patient patient);
    
    // Doctor-specific queries
    List<Appointment> findByDoctorOrderByAppointmentTimeDesc(Doctor doctor);
    List<Appointment> findByDoctor(Doctor doctor);
    
    // Doctor email-based queries (for authentication)
    @Query("SELECT COUNT(a) FROM Appointment a JOIN a.doctor d WHERE d.email = :email AND a.appointmentTime BETWEEN :startTime AND :endTime")
    Long countByDoctorEmailAndAppointmentTimeBetween(@Param("email") String email, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT a FROM Appointment a JOIN a.doctor d WHERE d.email = :email AND a.appointmentTime BETWEEN :startTime AND :endTime ORDER BY a.appointmentTime ASC")
    List<Appointment> findByDoctorEmailAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(
        @Param("email") String email, 
        @Param("startTime") LocalDateTime startTime, 
        @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT a FROM Appointment a JOIN a.doctor d WHERE d.email = :email ORDER BY a.appointmentTime DESC")
    List<Appointment> findByDoctorEmailOrderByAppointmentTimeDesc(@Param("email") String email);

    // Entity-based queries (robust when username != email)

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor = :doctor AND a.appointmentTime BETWEEN :startTime AND :endTime")
    Long countByDoctorAndAppointmentTimeBetween(@Param("doctor") Doctor doctor,
                                                @Param("startTime") java.time.LocalDateTime startTime,
                                                @Param("endTime") java.time.LocalDateTime endTime);

    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor AND a.appointmentTime BETWEEN :startTime AND :endTime ORDER BY a.appointmentTime ASC")
    List<Appointment> findByDoctorAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(@Param("doctor") Doctor doctor,
                                                                                      @Param("startTime") java.time.LocalDateTime startTime,
                                                                                      @Param("endTime") java.time.LocalDateTime endTime);
    
    // Additional query methods if needed
    List<Appointment> findByPatientIdAndStatus(Long patientId, String status, Sort sort);
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, String status, Sort sort);
}