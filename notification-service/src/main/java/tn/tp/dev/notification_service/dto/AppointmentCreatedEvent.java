package tn.tp.dev.notification_service.dto;

import java.time.LocalDateTime;

public record AppointmentCreatedEvent(
        Long appointmentId,
        String patientUsername,
        Long doctorId,
        String doctorName,
        String doctorUsername,
        LocalDateTime startTime) {

    public AppointmentCreatedEvent(
            Long appointmentId, String patientUsername, Long doctorId, String doctorName, LocalDateTime startTime) {
        this(appointmentId, patientUsername, doctorId, doctorName, null, startTime);
    }
}
