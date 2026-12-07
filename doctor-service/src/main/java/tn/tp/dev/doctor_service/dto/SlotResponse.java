package tn.tp.dev.doctor_service.dto;

import java.time.LocalDateTime;
import tn.tp.dev.doctor_service.model.Slot;
import tn.tp.dev.doctor_service.model.SlotStatus;

public record SlotResponse(
        Long id,
        Long doctorId,
        String doctorName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        SlotStatus status) {

    public static SlotResponse from(Slot slot) {
        return new SlotResponse(
                slot.getId(),
                slot.getDoctor().getId(),
                slot.getDoctor().getName(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.getStatus());
    }
}
