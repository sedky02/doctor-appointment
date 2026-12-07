package tn.tp.dev.appointment_service.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.tp.dev.appointment_service.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientUsernameOrderByStartTime(String patientUsername);
}
