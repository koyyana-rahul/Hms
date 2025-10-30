package com.hms.controller;

import dto.AppointmentViewDTO;
import com.hms.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/records")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping
    public String viewRecords(Model model,
                             @RequestParam(value = "patientName", required = false) String patientName,
                             @RequestParam(value = "doctorName", required = false) String doctorName,
                             @RequestParam(value = "date", required = false) String date) {
        model.addAttribute("records", medicalRecordService.searchRecords(patientName, doctorName, date));
        model.addAttribute("patientName", patientName);
        model.addAttribute("doctorName", doctorName);
        model.addAttribute("date", date);
        return "records";
    }
}
