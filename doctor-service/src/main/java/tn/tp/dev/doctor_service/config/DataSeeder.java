package tn.tp.dev.doctor_service.config;

import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.tp.dev.doctor_service.model.Doctor;
import tn.tp.dev.doctor_service.model.Slot;
import tn.tp.dev.doctor_service.repository.DoctorRepository;
import tn.tp.dev.doctor_service.repository.SlotRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DoctorRepository doctors;
    private final SlotRepository slots;

    public DataSeeder(DoctorRepository doctors, SlotRepository slots) {
        this.doctors = doctors;
        this.slots = slots;
    }

    @Override
    public void run(String... args) {
        seed(new Doctor("Dr. Sami Ben Ali", "Cardiologie", "dr.sami"));
        seed(new Doctor("Dr. Leila Trabelsi", "Dermatologie", "dr.leila"));
    }

    private void seed(Doctor doctor) {
        doctors.save(doctor);
        LocalDateTime start = LocalDateTime.now().plusDays(1).with(LocalTime.of(9, 0)).withSecond(0).withNano(0);
        for (int i = 0; i < 4; i++) {
            slots.save(new Slot(doctor, start.plusMinutes(30L * i), start.plusMinutes(30L * (i + 1))));
        }
    }
}
