package tn.tp.dev.doctor_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.dev.doctor_service.model.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
}
