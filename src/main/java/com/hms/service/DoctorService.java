package com.hms.service;

import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorService {
    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<Doctor> listDoctors(String name, String specialization, String sortBy, String sortDir) {
        Sort sort = Sort.by(
                sortDir != null && sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy != null ? sortBy : "id");

        if (name != null && !name.isEmpty()) {
            return doctorRepository.findByNameContainingIgnoreCase(name, sort);
        } else if (specialization != null && !specialization.isEmpty()) {
            return doctorRepository.findBySpecializationContainingIgnoreCase(specialization, sort);
        } else {
            return doctorRepository.findAll(sort);
        }
    }

    public Doctor addDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public void deleteDoctor(Long id) {
        doctorRepository.deleteById(id);
    }

    public Doctor findByEmail(String email) {
        return doctorRepository.findByEmail(email).orElse(null);
    }

    public Doctor save(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public List<Appointment> getUpcomingAppointmentsForDoctor(Doctor doctor) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime farFuture = now.plusYears(10); // Arbitrary far future date
        return appointmentRepository.findByDoctorAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(doctor, now, farFuture);
    }

    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }
}
