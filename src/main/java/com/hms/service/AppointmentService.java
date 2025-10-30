package com.hms.service;

import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.Patient;
import com.hms.entity.User;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public List<Appointment> listAppointments(Long patientId, Long doctorId, String status, String sortBy, String sortDir) {
        Sort sort = Sort.by(
                sortDir != null && sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy != null ? sortBy : "id");
        if (patientId != null) {
            return appointmentRepository.findByPatientId(patientId, sort);
        } else if (doctorId != null) {
            return appointmentRepository.findByDoctorId(doctorId, sort);
        } else if (status != null && !status.isEmpty()) {
            return appointmentRepository.findByStatus(status, sort);
        } else {
            return appointmentRepository.findAll(sort);
        }
    }

    public Appointment addAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    public void deleteAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Patient findOrCreatePatientForUser(User user) {
        Patient patient = patientRepository.findByEmail(user.getEmail())
                .orElse(patientRepository.findByEmail(user.getUsername()).orElse(null));
        if (patient == null) {
            patient = new Patient();
            patient.setName(user.getUsername());
            patient.setEmail(user.getEmail());
            patient.setPhone(user.getPhone() != null ? user.getPhone() : "");
            patient.setDisease("General");
            patient = patientRepository.save(patient);
        }
        return patient;
    }

    public List<Appointment> getAppointmentsForPatient(Patient patient) {
        return appointmentRepository.findByPatientOrderByAppointmentTimeDesc(patient);
    }

    public Appointment createPatientAppointment(Appointment appointment, Patient patient, Doctor doctor) {
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        if (appointment.getStatus() == null || appointment.getStatus().isBlank()) {
            appointment.setStatus("PENDING");
        }
        return appointmentRepository.save(appointment);
    }

    public Optional<Doctor> findDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

    public Patient updatePatientProfile(Patient existingPatient, Patient updatedData, User user) {
        existingPatient.setName(updatedData.getName());
        existingPatient.setPhone(updatedData.getPhone());
        existingPatient.setDisease(updatedData.getDisease());
        existingPatient.setEmail(user.getEmail());
        return patientRepository.save(existingPatient);
    }

    public Appointment scheduleAppointment(Appointment appointment) {
        return addAppointment(appointment);
    }
}
