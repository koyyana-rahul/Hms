package com.hms.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Patient patient;
    
    @ManyToOne
    private Doctor doctor;
    
    private LocalDateTime appointmentTime;
    private String status; // SCHEDULED, CONFIRMED, COMPLETED, CANCELLED
    private String notes; // Reason for visit or additional notes
    private String purpose; // Purpose of the appointment
    private Integer duration; // Duration in minutes
}