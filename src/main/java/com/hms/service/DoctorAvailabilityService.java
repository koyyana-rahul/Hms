package com.hms.service;

import com.hms.entity.Doctor;
import com.hms.entity.DoctorAvailability;
import com.hms.repository.DoctorAvailabilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorAvailabilityService {
    @Autowired
    private DoctorAvailabilityRepository doctorAvailabilityRepository;

    public List<DoctorAvailability> getAvailabilitiesForDoctor(Doctor doctor) {
        return doctorAvailabilityRepository.findByDoctorOrderByStartTimeAsc(doctor);
    }

    public DoctorAvailability addAvailability(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        DoctorAvailability availability = new DoctorAvailability();
        availability.setDoctor(doctor);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        return doctorAvailabilityRepository.save(availability);
    }

    public void deleteAvailability(Long id) {
        doctorAvailabilityRepository.deleteById(id);
    }
}

