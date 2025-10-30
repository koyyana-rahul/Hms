package com.hms.repository;
import com.hms.entity.Patient;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import com.hms.entity.Doctor;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByNameContainingIgnoreCase(String name, Sort sort);
    List<Patient> findByPhoneContaining(String phone, Sort sort);
    Optional<Patient> findByEmail(String email);
    
    // Doctor-related queries
    @Query("SELECT COUNT(DISTINCT p) FROM Patient p JOIN p.appointments a JOIN a.doctor d WHERE d.email = :doctorEmail")
    Long countByDoctorEmail(@Param("doctorEmail") String doctorEmail);
    
    @Query("SELECT DISTINCT p FROM Patient p JOIN p.appointments a JOIN a.doctor d WHERE d.email = :doctorEmail ORDER BY p.name ASC")
    List<Patient> findByDoctorEmail(@Param("doctorEmail") String doctorEmail);

    @Query("SELECT DISTINCT p FROM Patient p JOIN p.appointments a JOIN a.doctor d " +
           "WHERE d.email = :doctorEmail AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(p.phone) LIKE LOWER(CONCAT('%', :query, '%'))) ORDER BY p.name ASC")
    List<Patient> searchByDoctorEmailAndQuery(@Param("doctorEmail") String doctorEmail,
                                              @Param("query") String query);

    // Doctor-entity based queries (more reliable than email matching)
    @Query("SELECT COUNT(DISTINCT p) FROM Patient p JOIN p.appointments a WHERE a.doctor = :doctor")
    Long countByDoctor(@Param("doctor") Doctor doctor);

    @Query("SELECT DISTINCT p FROM Patient p JOIN p.appointments a WHERE a.doctor = :doctor ORDER BY p.name ASC")
    List<Patient> findByDoctor(@Param("doctor") Doctor doctor);
    
    // Additional query methods if needed
    List<Patient> findByNameContainingOrPhoneContainingAllIgnoreCase(
        String name, String phone, Sort sort);

    boolean existsByPhone(String phone);
}