package com.hms.service;

import com.hms.entity.Appointment;
import com.hms.entity.Doctor;
import com.hms.entity.DoctorAvailability;
import com.hms.entity.Patient;
import com.hms.entity.Specialization;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorAvailabilityRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DoctorDashboardService {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;

    public Optional<Doctor> findDoctorByEmail(String email) {
        return doctorRepository.findByEmail(email);
    }

    public List<Appointment> getAppointmentsForDoctor(Doctor doctor) {
        return appointmentRepository.findByDoctorOrderByAppointmentTimeDesc(doctor);
    }

    public List<Appointment> getTodaysAppointmentsForDoctor(Doctor doctor) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        return appointmentRepository.findByDoctorAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(
                doctor, startOfDay, endOfDay);
    }

    public List<Patient> getPatientsForDoctor(Doctor doctor, String query) {
        if (query != null && !query.trim().isEmpty()) {
            return patientRepository.searchByDoctorEmailAndQuery(doctor.getEmail(), query.trim());
        } else {
            return patientRepository.findByDoctor(doctor);
        }
    }

    public List<Appointment> getUpcomingAppointmentsForDoctor(Doctor doctor) {
        return appointmentRepository.findByDoctorOrderByAppointmentTimeDesc(doctor);
    }

    public List<DoctorAvailability> getAvailabilitySlotsForDoctor(Doctor doctor) {
        return availabilityRepository.findByDoctorOrderByStartTimeAsc(doctor);
    }

    public void updateAppointmentStatus(Long appointmentId, String status, String doctorEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            if (appointment.getDoctor() != null && appointment.getDoctor().getEmail().equals(doctorEmail)) {
                appointment.setStatus(status);
                appointmentRepository.save(appointment);
            }
        }
    }

    public Doctor updateDoctorProfile(String doctorEmail, String name, String phone, Specialization specialization) {
        Doctor doctor = doctorRepository.findByEmail(doctorEmail)
                .orElseGet(() -> {
                    Doctor d = new Doctor();
                    d.setEmail(doctorEmail);
                    return d;
                });
        doctor.setName(name);
        doctor.setPhone(phone);
        if (specialization != null) doctor.setSpecialization(specialization);
        return doctorRepository.save(doctor);
    }

    public boolean syncUserWithDoctorProfile(String doctorEmail, String phone, String username, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        boolean usernameChanged = false;
        // Also sync User entity (phone and optionally username) so changes reflect across the app
        userRepository.findByEmail(doctorEmail)
            .or(() -> userRepository.findByUsername(username))
            .ifPresent(user -> {
                if (phone != null && !phone.trim().isEmpty()) {
                    user.setPhone(phone);
                }
                if (username != null && !username.trim().isEmpty() && !username.equals(user.getUsername())) {
                    try {
                        user.setUsername(username.trim());
                        userRepository.save(user);
                    } catch (org.springframework.dao.DataIntegrityViolationException ex) {
                        // Likely unique constraint violation on username
                        redirectAttributes.addFlashAttribute("error", "Username is already taken. Please choose another.");
                    }
                } else {
                    // Save if only phone changed
                    if (phone != null && !phone.trim().isEmpty()) {
                        userRepository.save(user);
                    }
                }
            });
        return usernameChanged;
    }

    public void addAppointmentNotes(Long appointmentId, String notes, String doctorEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            if (appointment.getDoctor() != null && appointment.getDoctor().getEmail().equals(doctorEmail)) {
                appointment.setNotes(notes);
                appointmentRepository.save(appointment);
            }
        }
    }

    public Optional<Appointment> getAppointmentForDoctor(Long appointmentId, String doctorEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            if (appointment.getDoctor() != null && appointment.getDoctor().getEmail().equals(doctorEmail)) {
                return Optional.of(appointment);
            }
        }
        return Optional.empty();
    }

    public DoctorAvailability addAvailabilitySlot(String doctorEmail, String startTime, String endTime) {
        Optional<Doctor> docOpt = doctorRepository.findByEmail(doctorEmail);
        if (docOpt.isEmpty()) return null;
        try {
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(startTime);
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(endTime);
            if (end.isAfter(start)) {
                DoctorAvailability slot = new DoctorAvailability();
                slot.setDoctor(docOpt.get());
                slot.setStartTime(start);
                slot.setEndTime(end);
                return availabilityRepository.save(slot);
            }
        } catch (java.time.format.DateTimeParseException e) {
            // ignore or handle error
        }
        return null;
    }

    public void deleteAvailabilitySlot(Long id, String doctorEmail) {
        availabilityRepository.findById(id).ifPresent(slot -> {
            if (slot.getDoctor() != null && doctorEmail.equals(slot.getDoctor().getEmail())) {
                availabilityRepository.delete(slot);
            }
        });
    }

    public String resolveDoctorEmail(org.springframework.security.core.Authentication authentication) {
        String principalName = authentication.getName();
        return userRepository.findByUsername(principalName)
                .map(com.hms.entity.User::getEmail)
                .or(() -> userRepository.findByEmail(principalName).map(u -> principalName))
                .orElse(principalName);
    }
}
