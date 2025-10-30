package com.hms.controller;

import com.hms.entity.Appointment;
import com.hms.entity.Patient;
import com.hms.entity.Doctor;
import com.hms.entity.DoctorAvailability;
import com.hms.service.DoctorDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/doctor")
public class DoctorDashboardController {
    private final DoctorDashboardService doctorDashboardService;

    @GetMapping("/appointments")
    public String doctorAppointments(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String doctorEmail = doctorDashboardService.resolveDoctorEmail(authentication);
        var doctorOpt = doctorDashboardService.findDoctorByEmail(doctorEmail);
        List<Appointment> appointments = List.of();
        List<Appointment> todaysAppointments = List.of();
        String displayName = authentication.getName();
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            appointments = doctorDashboardService.getAppointmentsForDoctor(doctor);
            todaysAppointments = doctorDashboardService.getTodaysAppointmentsForDoctor(doctor);
            if (doctor.getName() != null) displayName = doctor.getName();
        }
        model.addAttribute("appointments", appointments);
        model.addAttribute("todaysAppointments", todaysAppointments);
        model.addAttribute("appointment", new Appointment());
        model.addAttribute("displayName", displayName);
        return "doctor-appointments";
    }

    @GetMapping("/patients")
    public String doctorPatients(@RequestParam(name = "q", required = false) String query,
                                 Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String doctorEmail = doctorDashboardService.resolveDoctorEmail(authentication);
        var doctorOpt = doctorDashboardService.findDoctorByEmail(doctorEmail);
        List<Patient> patients = List.of();
        String displayName = authentication.getName();
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            patients = doctorDashboardService.getPatientsForDoctor(doctor, query);
            if (doctor.getName() != null) displayName = doctor.getName();
        }
        model.addAttribute("patients", patients);
        model.addAttribute("q", query);
        model.addAttribute("patientCount", patients != null ? patients.size() : 0);
        model.addAttribute("displayName", displayName);
        return "doctor-patients";
    }

    // Removed conflicting schedule slot methods to resolve ambiguous mapping
    // @GetMapping("/schedule")
    // public String doctorSchedule(...) { ... }

    @PostMapping("/appointments/update-status")
    public String updateAppointmentStatus(@RequestParam Long appointmentId, 
                                        @RequestParam String status,
                                        Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String doctorEmail = doctorDashboardService.resolveDoctorEmail(authentication);
        doctorDashboardService.updateAppointmentStatus(appointmentId, status, doctorEmail);
        return "redirect:/doctor/appointments";
    }

    @PostMapping("/appointments/add-notes")
    public String addAppointmentNotes(@RequestParam Long appointmentId, 
                                    @RequestParam String notes,
                                    Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String doctorEmail = doctorDashboardService.resolveDoctorEmail(authentication);
        doctorDashboardService.addAppointmentNotes(appointmentId, notes, doctorEmail);
        return "redirect:/doctor/appointments";
    }

    @GetMapping("/appointments/{id}")
    public String viewAppointment(@PathVariable Long id, Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String doctorEmail = doctorDashboardService.resolveDoctorEmail(authentication);
        var appointmentOpt = doctorDashboardService.getAppointmentForDoctor(id, doctorEmail);
        if (appointmentOpt.isPresent()) {
            model.addAttribute("appointment", appointmentOpt.get());
            return "doctor-appointment-detail";
        }
        return "redirect:/doctor/appointments";
    }

    // Removed conflicting schedule slot methods to resolve ambiguous mapping
    // @PostMapping("/schedule/add")
    // public String addAvailability(...) { ... }
    // @PostMapping("/schedule/delete/{id}")
    // public String deleteAvailability(...) { ... }
}
