package com.hms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.hms.entity.Appointment;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import org.springframework.beans.factory.annotation.Autowired;

@Controller
public class HomeController {
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // Check if user is a patient and redirect to their appointments page
        if (authorities.contains(new SimpleGrantedAuthority("ROLE_PATIENT"))) {
            return "redirect:/appointments/patient";
        }

        // For ADMIN role, redirect to admin dashboard
        if (authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin-dashboard";
        }

        // For DOCTOR role, redirect to doctor dashboard
        if (authorities.contains(new SimpleGrantedAuthority("ROLE_DOCTOR"))) {
            return "redirect:/doctor-dashboard";
        }

        // For all other roles (RECEPTIONIST, NURSE), show the main dashboard
        model.addAttribute("patientCount", patientRepository.count());
        model.addAttribute("doctorCount", doctorRepository.count());
        model.addAttribute("appointmentCount", appointmentRepository.count());
        return "dashboard";
    }
    
    @GetMapping("/doctor-dashboard")
    public String doctorDashboard(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            String doctorEmail = authentication.getName();
            LocalDate today = LocalDate.now();
            LocalDateTime startOfDay = today.atStartOfDay();
            LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
            
            // Get today's appointments
            List<Appointment> todaysAppointments = appointmentRepository
                .findByDoctorEmailAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(
                    doctorEmail, startOfDay, endOfDay);
            
            // Get counts
            Long appointmentCount = (long) todaysAppointments.size();
            Long patientCount = patientRepository.countByDoctorEmail(doctorEmail);
            
            // For available slots, we'll use a default value for now
            // You can implement proper calculation based on doctor's schedule
            int availableSlots = 0; // Default value
            
            model.addAttribute("appointmentCount", appointmentCount);
            model.addAttribute("patientCount", patientCount);
            model.addAttribute("availableSlots", availableSlots);
            model.addAttribute("todaysAppointments", todaysAppointments);
            
        } catch (Exception e) {
            // Log the error
            e.printStackTrace();
            // Set default values
            model.addAttribute("appointmentCount", 0);
            model.addAttribute("patientCount", 0);
            model.addAttribute("availableSlots", 0);
            model.addAttribute("todaysAppointments", new ArrayList<Appointment>());
        }
        
        return "doctor-dashboard";
    }
    
    // Helper method to calculate available slots for the week
    private int calculateAvailableSlotsForWeek(String doctorEmail) {
        // This is a placeholder implementation
        // You should implement this based on your scheduling logic
        // For example, query the doctor's schedule and count available slots
        return 15; // Example value
    }

    @GetMapping("/admin-dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("patientCount", patientRepository.count());
        model.addAttribute("doctorCount", doctorRepository.count());
        model.addAttribute("appointmentCount", appointmentRepository.count());
        return "admin-dashboard";
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }


    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}