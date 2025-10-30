package com.hms.controller;

import com.hms.entity.Appointment;
import com.hms.entity.Patient;
import com.hms.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Sort;
import java.util.List;


@Controller
@RequestMapping("/appointments")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;

    @GetMapping
    public String listAppointments(Model model,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {
        var appointments = appointmentService.listAppointments(patientId, doctorId, status, sortBy, sortDir);
        model.addAttribute("appointments", appointments);
        model.addAttribute("patients", appointmentService.getAllPatients());
        model.addAttribute("doctors", appointmentService.getAllDoctors());
        model.addAttribute("appointment", new Appointment());
        return "appointments";
    }

    @PostMapping
    public String addAppointment(@ModelAttribute Appointment appointment) {
        appointmentService.addAppointment(appointment);
        return "redirect:/appointments";
    }

    @GetMapping("/delete/{id}")
    public String deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return "redirect:/appointments";
    }

    @GetMapping("/patient")
    public String patientAppointments(Model model, Authentication authentication,
                                      @RequestParam(required = false) String success,
                                      @RequestParam(required = false) String profileUpdated) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String username = authentication.getName();
        var userOpt = appointmentService.findUserByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getRole() == com.hms.entity.Role.PATIENT) {
            Patient patient = appointmentService.findOrCreatePatientForUser(userOpt.get());
            var appointments = appointmentService.getAppointmentsForPatient(patient);
            model.addAttribute("appointments", appointments);
            model.addAttribute("patient", patient);
            model.addAttribute("doctors", appointmentService.getAllDoctors());
            model.addAttribute("appointment", new Appointment());
            if ("true".equals(success)) {
                model.addAttribute("successMessage", "Appointment booked successfully!");
            }
            if ("true".equals(profileUpdated)) {
                model.addAttribute("successMessage", "Profile updated successfully!");
            }
            return "patient-dashboard";
        }
        return "redirect:/access-denied";
    }

    @PostMapping("/patient")
    public String createPatientAppointment(@ModelAttribute Appointment appointment,
                                           Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String username = authentication.getName();
        var userOpt = appointmentService.findUserByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getRole() == com.hms.entity.Role.PATIENT) {
            Patient patient = appointmentService.findOrCreatePatientForUser(userOpt.get());
            if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
                return "redirect:/appointments/patient";
            }
            var doctorOpt = appointmentService.findDoctorById(appointment.getDoctor().getId());
            if (doctorOpt.isEmpty()) {
                return "redirect:/appointments/patient";
            }
            appointmentService.createPatientAppointment(appointment, patient, doctorOpt.get());
            return "redirect:/appointments/patient?success=true";
        }
        return "redirect:/access-denied";
    }

    @GetMapping("/patient/profile")
    public String editPatientProfile(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String username = authentication.getName();
        var userOpt = appointmentService.findUserByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getRole() == com.hms.entity.Role.PATIENT) {
            Patient patient = appointmentService.findOrCreatePatientForUser(userOpt.get());
            model.addAttribute("patient", patient);
            model.addAttribute("user", userOpt.get());
            return "patient-profile-edit";
        }
        return "redirect:/access-denied";
    }

    @PostMapping("/patient/profile")
    public String updatePatientProfile(@ModelAttribute Patient patient,
                                       Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String username = authentication.getName();
        var userOpt = appointmentService.findUserByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getRole() == com.hms.entity.Role.PATIENT) {
            Patient existingPatient = appointmentService.findOrCreatePatientForUser(userOpt.get());
            appointmentService.updatePatientProfile(existingPatient, patient, userOpt.get());
            return "redirect:/appointments/patient?profileUpdated=true";
        }
        return "redirect:/access-denied";
    }
}
