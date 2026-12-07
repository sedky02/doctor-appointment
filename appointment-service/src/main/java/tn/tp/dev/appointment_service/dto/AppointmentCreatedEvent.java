package tn.tp.dev.appointment_service.dto;

import java.time.LocalDateTime;

public record AppointmentCreatedEvent(
        Long appointmentId,
        String patientUsername,
        Long doctorId,
        String doctorName,
        LocalDateTime startTime) {
}
