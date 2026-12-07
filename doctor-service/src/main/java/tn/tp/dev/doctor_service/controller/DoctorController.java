package tn.tp.dev.doctor_service.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.tp.dev.doctor_service.dto.CreateDoctorRequest;
import tn.tp.dev.doctor_service.dto.CreateSlotRequest;
import tn.tp.dev.doctor_service.dto.DoctorResponse;
import tn.tp.dev.doctor_service.dto.SlotResponse;
import tn.tp.dev.doctor_service.model.SlotStatus;
import tn.tp.dev.doctor_service.service.DoctorService;
import tn.tp.dev.doctor_service.service.SlotService;

@RestController
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService doctors;
    private final SlotService slots;

    public DoctorController(DoctorService doctors, SlotService slots) {
        this.doctors = doctors;
        this.slots = slots;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponse create(@Valid @RequestBody CreateDoctorRequest request) {
        return doctors.create(request);
    }

    @GetMapping
    public List<DoctorResponse> findAll() {
        return doctors.findAll();
    }

    @GetMapping("/{id}")
    public DoctorResponse findById(@PathVariable Long id) {
        return doctors.findById(id);
    }

    @PostMapping("/{id}/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotResponse createSlot(@PathVariable Long id, @Valid @RequestBody CreateSlotRequest request) {
        return slots.create(id, request);
    }

    @GetMapping("/{id}/slots")
    public List<SlotResponse> findSlots(@PathVariable Long id, @RequestParam(required = false) SlotStatus status) {
        return slots.findByDoctor(id, status);
    }
}
