package com.hms.service;

import com.hms.entity.Appointment;
import com.hms.repository.AppointmentRepository;
import dto.AppointmentViewDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicalRecordService {
    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<AppointmentViewDTO> getAllRecords() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return appointments.stream().map(app ->
                new AppointmentViewDTO(
                        app.getId(),
                        app.getPatient().getName(),
                        app.getPatient().getEmail(),
                        app.getPatient().getPhone(),
                        app.getPatient().getDisease(),
                        app.getDoctor().getName(),
                        app.getAppointmentTime()
                )
        ).collect(Collectors.toList());
    }

    public List<AppointmentViewDTO> searchRecords(String patientName, String doctorName, String date) {
        List<Appointment> appointments = appointmentRepository.findAll();
        return appointments.stream()
                .filter(app -> (patientName == null || app.getPatient().getName().toLowerCase().contains(patientName.toLowerCase())))
                .filter(app -> (doctorName == null || app.getDoctor().getName().toLowerCase().contains(doctorName.toLowerCase())))
                .filter(app -> {
                    if (date == null || date.isEmpty()) return true;
                    String appDate = app.getAppointmentTime().toLocalDate().toString();
                    return appDate.equals(date);
                })
                .map(app -> new AppointmentViewDTO(
                        app.getId(),
                        app.getPatient().getName(),
                        app.getPatient().getEmail(),
                        app.getPatient().getPhone(),
                        app.getPatient().getDisease(),
                        app.getDoctor().getName(),
                        app.getAppointmentTime()
                ))
                .collect(Collectors.toList());
    }
}
