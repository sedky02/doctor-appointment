package tn.tp.dev.appointment_service.dto;

import java.time.LocalDateTime;

public record ReservedSlot(
        Long id,
        Long doctorId,
        String doctorName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status) {
}
