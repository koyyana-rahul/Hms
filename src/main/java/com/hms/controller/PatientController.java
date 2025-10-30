package com.hms.controller;
import com.hms.entity.Patient;
import com.hms.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/patients")
public class PatientController {
    @Autowired
    private PatientService patientService;

    @GetMapping
    public String listPatients(Model model,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir) {

        List<Patient> patients = patientService.listPatients(name, phone, sortBy, sortDir);
        model.addAttribute("patients", patients);
        model.addAttribute("patient", new Patient());
        return "patients";
    }

    @PostMapping
    public String addPatient(@Valid @ModelAttribute Patient patient, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("patients", patientService.listPatients(null, null, null, null));
            return "patients";
        }
        patientService.addPatient(patient);
        return "redirect:/patients";
    }

    @GetMapping("/edit/{id}")
    public String editPatientForm(@PathVariable Long id, Model model) {
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            throw new IllegalArgumentException("Invalid patient Id:" + id);
        }
        model.addAttribute("patient", patient);
        return "edit-patient";
    }

    @PostMapping("/edit/{id}")
    public String updatePatient(@PathVariable Long id,
            @Valid @ModelAttribute("patient") Patient patient,
            BindingResult result) {
        if (result.hasErrors()) {
            return "edit-patient";
        }
        Patient existingPatient = patientService.getPatientById(id);
        if (existingPatient == null) {
            throw new IllegalArgumentException("Invalid patient Id:" + id);
        }
        existingPatient.setName(patient.getName());
        existingPatient.setEmail(patient.getEmail());
        existingPatient.setPhone(patient.getPhone());
        existingPatient.setDisease(patient.getDisease());
        patientService.addPatient(existingPatient);
        return "redirect:/patients";
    }

    @GetMapping("/delete/{id}")
    public String deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return "redirect:/patients";
    }
}