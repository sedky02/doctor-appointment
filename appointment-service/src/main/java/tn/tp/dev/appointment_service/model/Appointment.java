package tn.tp.dev.appointment_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String patientUsername;
    private Long doctorId;
    private String doctorName;
    private Long slotId;
    private LocalDateTime startTime;
    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.CONFIRMED;

    protected Appointment() {
    }

    public Appointment(String patientUsername, Long doctorId, String doctorName, Long slotId, LocalDateTime startTime) {
        this.patientUsername = patientUsername;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.slotId = slotId;
        this.startTime = startTime;
    }

    public Long getId() { return id; }
    public String getPatientUsername() { return patientUsername; }
    public Long getDoctorId() { return doctorId; }
    public String getDoctorName() { return doctorName; }
    public Long getSlotId() { return slotId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public AppointmentStatus getStatus() { return status; }
}
