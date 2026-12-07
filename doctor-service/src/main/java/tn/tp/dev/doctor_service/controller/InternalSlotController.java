package tn.tp.dev.doctor_service.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.tp.dev.doctor_service.dto.SlotResponse;
import tn.tp.dev.doctor_service.service.SlotService;

@RestController
@RequestMapping("/internal/slots")
public class InternalSlotController {

    private final SlotService slots;

    public InternalSlotController(SlotService slots) {
        this.slots = slots;
    }

    @PutMapping("/{id}/reserve")
    public SlotResponse reserve(@PathVariable Long id) {
        return slots.reserve(id);
    }
}
