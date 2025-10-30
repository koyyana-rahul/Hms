package com.hms.controller;

import com.hms.entity.Doctor;
import com.hms.entity.DoctorAvailability;
import com.hms.entity.Specialization;
import com.hms.entity.User;
import com.hms.repository.UserRepository;
import com.hms.service.DoctorAvailabilityService;
import com.hms.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Controller
@RequestMapping("/doctor")
public class DoctorController {
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DoctorAvailabilityService doctorAvailabilityService;

    @GetMapping("/profile")
    public String showProfile(Model model, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("error", "You must be logged in to view your profile.");
            return "redirect:/login";
        }
        Doctor doctor = doctorService.findByEmail(currentUser.getEmail());
        if (doctor == null) {
            redirectAttributes.addFlashAttribute("error", "Doctor profile not found.");
            return "redirect:/login";
        }
        // Set displayName for navbar (doctor's name if doctor, else username)
        model.addAttribute("displayName", doctor.getName() != null ? doctor.getName() : currentUser.getUsername());
        model.addAttribute("doctor", doctor);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("specializations", Specialization.values());
        return "doctor-profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String username,
                                @RequestParam String name,
                                @RequestParam String specialization,
                                @RequestParam(required = false) String phone,
                                RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();
        User user = userRepository.findByUsername(currentUsername).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }
        Doctor doctor = doctorService.findByEmail(user.getEmail());
        if (doctor == null) {
            redirectAttributes.addFlashAttribute("error", "Doctor profile not found.");
            return "redirect:/login";
        }
        // Update username if changed and not taken
        if (!username.equals(user.getUsername())) {
            if (userRepository.findByUsername(username).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Username already taken.");
                return "redirect:/doctor/profile";
            }
            user.setUsername(username);
        }
        // Update phone if changed and not taken
        if (phone != null && !phone.equals(user.getPhone())) {
            if (userRepository.existsByPhone(phone)) {
                redirectAttributes.addFlashAttribute("error", "Phone number already in use.");
                return "redirect:/doctor/profile";
            }
            user.setPhone(phone);
        }
        userRepository.save(user);
        // Update doctor fields
        doctor.setName(name);
        if (phone != null) doctor.setPhone(phone);
        try {
            doctor.setSpecialization(Specialization.valueOf(specialization));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Invalid specialization.");
            return "redirect:/doctor/profile";
        }
        doctorService.save(doctor);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/doctor/profile";
    }

    @GetMapping("/schedule")
    public String showSchedule(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);
        Doctor doctor = null;
        if (currentUser != null) {
            doctor = doctorService.findByEmail(currentUser.getEmail());
        }
        if (doctor != null) {
            model.addAttribute("availabilities", doctorAvailabilityService.getAvailabilitiesForDoctor(doctor));
            List<com.hms.entity.Appointment> upcomingAppointments = doctorService.getUpcomingAppointmentsForDoctor(doctor);
            model.addAttribute("upcomingAppointments", upcomingAppointments);
        } else {
            model.addAttribute("availabilities", java.util.Collections.emptyList());
            model.addAttribute("upcomingAppointments", java.util.Collections.emptyList());
        }
        return "doctor-schedule";
    }

    @PostMapping("/schedule/add")
    public String addScheduleSlot(@RequestParam String startTime,
                                  @RequestParam String endTime,
                                  RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);
        Doctor doctor = null;
        if (currentUser != null) {
            doctor = doctorService.findByEmail(currentUser.getEmail());
        }
        if (doctor == null) {
            redirectAttributes.addFlashAttribute("error", "Doctor not found.");
            return "redirect:/doctor/schedule";
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);
            if (end.isBefore(start) || end.equals(start)) {
                redirectAttributes.addFlashAttribute("error", "End time must be after start time.");
                return "redirect:/doctor/schedule";
            }
            doctorAvailabilityService.addAvailability(doctor, start, end);
            redirectAttributes.addFlashAttribute("success", "Slot added successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Invalid date/time format.");
        }
        return "redirect:/doctor/schedule";
    }

    @PostMapping("/schedule/delete")
    public String deleteScheduleSlot(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            doctorAvailabilityService.deleteAvailability(id);
            redirectAttributes.addFlashAttribute("success", "Slot deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Could not delete slot.");
        }
        return "redirect:/doctor/schedule";
    }
}
