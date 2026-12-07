package tn.tp.dev.doctor_service.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.tp.dev.doctor_service.dto.CreateSlotRequest;
import tn.tp.dev.doctor_service.dto.SlotResponse;
import tn.tp.dev.doctor_service.exception.ResourceNotFoundException;
import tn.tp.dev.doctor_service.exception.SlotConflictException;
import tn.tp.dev.doctor_service.model.Doctor;
import tn.tp.dev.doctor_service.model.Slot;
import tn.tp.dev.doctor_service.model.SlotStatus;
import tn.tp.dev.doctor_service.repository.SlotRepository;

@Service
public class SlotService {

    private final SlotRepository slots;
    private final DoctorService doctors;

    public SlotService(SlotRepository slots, DoctorService doctors) {
        this.slots = slots;
        this.doctors = doctors;
    }

    @Transactional
    public SlotResponse create(Long doctorId, CreateSlotRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }
        Doctor doctor = doctors.getDoctor(doctorId);
        boolean overlaps = slots.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
                doctorId, request.endTime(), request.startTime());
        if (overlaps) {
            throw new SlotConflictException("Slot overlaps an existing slot of doctor " + doctorId);
        }
        return SlotResponse.from(slots.save(new Slot(doctor, request.startTime(), request.endTime())));
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> findByDoctor(Long doctorId, SlotStatus status) {
        doctors.getDoctor(doctorId);
        List<Slot> result = status == null
                ? slots.findByDoctorIdOrderByStartTime(doctorId)
                : slots.findByDoctorIdAndStatusOrderByStartTime(doctorId, status);
        return result.stream().map(SlotResponse::from).toList();
    }

    @Transactional
    public SlotResponse reserve(Long slotId) {
        Slot slot = slots.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot " + slotId + " not found"));
        if (slot.isBooked()) {
            throw new SlotConflictException("Slot " + slotId + " is already booked");
        }
        slot.book();
        return SlotResponse.from(slots.saveAndFlush(slot));
    }
}
