package tn.tp.dev.appointment_service.dto;

import java.time.LocalDateTime;
import tn.tp.dev.appointment_service.model.Appointment;
import tn.tp.dev.appointment_service.model.AppointmentStatus;

public record AppointmentResponse(
        Long id,
        String patientUsername,
        Long doctorId,
        String doctorName,
        Long slotId,
        LocalDateTime startTime,
        AppointmentStatus status) {

    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatientUsername(),
                appointment.getDoctorId(),
                appointment.getDoctorName(),
                appointment.getSlotId(),
                appointment.getStartTime(),
                appointment.getStatus());
    }
}
