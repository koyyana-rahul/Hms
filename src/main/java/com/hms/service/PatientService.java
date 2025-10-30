package com.hms.service;

import com.hms.entity.Patient;
import com.hms.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientService {
    @Autowired
    private PatientRepository patientRepository;

    public List<Patient> listPatients(String name, String phone, String sortBy, String sortDir) {
        Sort sort = Sort.by(
                sortDir != null && sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy != null ? sortBy : "id");

        if (name != null && !name.isEmpty()) {
            return patientRepository.findByNameContainingIgnoreCase(name, sort);
        } else if (phone != null && !phone.isEmpty()) {
            return patientRepository.findByPhoneContaining(phone, sort);
        } else {
            return patientRepository.findAll(sort);
        }
    }

    public Patient addPatient(Patient patient) {
        return patientRepository.save(patient);
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id).orElse(null);
    }
}
