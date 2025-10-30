package com.hms.controller;

import com.hms.entity.Patient;
import com.hms.entity.Doctor;
import com.hms.entity.Role;
import com.hms.entity.User;
import com.hms.repository.PatientRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.beans.factory.annotation.Autowired;

@ControllerAdvice
public class GlobalControllerAdvice {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() && 
            !authentication.getName().equals("anonymousUser")) {
            
            String username = authentication.getName();
            var userOpt = userRepository.findByUsername(username);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                model.addAttribute("currentUser", user);
                
                // For patients, try to get the display name from Patient entity
                if (user.getRole() == Role.PATIENT) {
                    Patient patient = patientRepository.findByEmail(user.getEmail())
                        .orElse(patientRepository.findByEmail(username).orElse(null));
                    
                    if (patient != null && patient.getName() != null && !patient.getName().trim().isEmpty()) {
                        model.addAttribute("displayName", patient.getName());
                    } else {
                        model.addAttribute("displayName", user.getUsername());
                    }
                } else if (user.getRole() == Role.DOCTOR) {
                    // Prefer the Doctor entity's name for display
                    Doctor doctor = doctorRepository.findByEmail(user.getEmail())
                            .orElse(doctorRepository.findByEmail(username).orElse(null));
                    if (doctor != null && doctor.getName() != null && !doctor.getName().trim().isEmpty()) {
                        model.addAttribute("displayName", doctor.getName());
                    } else {
                        model.addAttribute("displayName", user.getUsername());
                    }
                } else {
                    model.addAttribute("displayName", user.getUsername());
                }
            }
        }
    }
}
