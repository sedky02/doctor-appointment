package tn.tp.dev.appointment_service.dto;

import jakarta.validation.constraints.NotNull;

public record CreateAppointmentRequest(@NotNull Long doctorId, @NotNull Long slotId) {
}
