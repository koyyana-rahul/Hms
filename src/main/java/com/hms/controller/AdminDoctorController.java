package com.hms.controller;

import com.hms.entity.Doctor;
import com.hms.entity.Specialization;
import com.hms.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AdminDoctorController {
    @Autowired
    private DoctorService doctorService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/doctors")
    public String listDoctorsForAdmin(Model model) {
        List<Doctor> doctors = doctorService.findAll();
        model.addAttribute("doctors", doctors);
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("specializations", Specialization.values());
        return "doctors";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/doctors")
    public String addDoctorForAdmin(@ModelAttribute Doctor doctor, org.springframework.validation.BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("doctors", doctorService.findAll());
            model.addAttribute("specializations", Specialization.values());
            return "doctors";
        }
        doctorService.addDoctor(doctor);
        return "redirect:/doctors";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/doctors/delete/{id}")
    public String deleteDoctorForAdmin(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
        return "redirect:/doctors";
    }
}

