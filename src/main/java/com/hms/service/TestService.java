package com.hms.service;

import com.hms.entity.User;
import com.hms.entity.Patient;
import com.hms.entity.Role;
import com.hms.repository.UserRepository;
import com.hms.repository.PatientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public String createTestPatient() {
        var existingUser = userRepository.findByUsername("patient1");
        if (existingUser.isPresent()) {
            var existingPatient = patientRepository.findByEmail(existingUser.get().getEmail());
            if (existingPatient.isEmpty()) {
                Patient patient = new Patient();
                patient.setName("Test Patient");
                patient.setEmail(existingUser.get().getEmail());
                patient.setPhone("1234567890");
                patient.setDisease("General Checkup");
                patientRepository.save(patient);
                return "Patient record created for existing user: username=patient1, email=" + existingUser.get().getEmail();
            }
            return "Test patient already exists: username=patient1, password=password, email=" + existingUser.get().getEmail();
        }
        User user = new User();
        user.setUsername("patient1");
        user.setPassword(passwordEncoder.encode("password"));
        user.setRole(Role.PATIENT);
        user.setEmail("patient1@example.com");
        user.setPhone("1234567890");
        userRepository.save(user);
        Patient patient = new Patient();
        patient.setName("Test Patient");
        patient.setEmail(user.getEmail());
        patient.setPhone(user.getPhone());
        patient.setDisease("General Checkup");
        patientRepository.save(patient);
        return "Test patient created: username=patient1, password=password, email=" + user.getEmail();
    }

    public String getAllUsersAsString() {
        StringBuilder sb = new StringBuilder("All users:\n");
        userRepository.findAll().forEach(user -> {
            sb.append("Username: ").append(user.getUsername())
              .append(", Role: ").append(user.getRole())
              .append(", Email: ").append(user.getEmail())
              .append("\n");
        });
        return sb.toString();
    }
}
