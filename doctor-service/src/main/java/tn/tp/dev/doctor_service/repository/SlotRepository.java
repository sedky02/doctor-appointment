package tn.tp.dev.doctor_service.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.dev.doctor_service.model.Slot;
import tn.tp.dev.doctor_service.model.SlotStatus;

public interface SlotRepository extends JpaRepository<Slot, Long> {

    List<Slot> findByDoctorIdOrderByStartTime(Long doctorId);

    List<Slot> findByDoctorIdAndStatusOrderByStartTime(Long doctorId, SlotStatus status);

    boolean existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long doctorId, LocalDateTime end, LocalDateTime start);
}
