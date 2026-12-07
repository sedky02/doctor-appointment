package tn.tp.dev.doctor_service.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.tp.dev.doctor_service.dto.CreateDoctorRequest;
import tn.tp.dev.doctor_service.dto.DoctorResponse;
import tn.tp.dev.doctor_service.exception.ResourceNotFoundException;
import tn.tp.dev.doctor_service.model.Doctor;
import tn.tp.dev.doctor_service.repository.DoctorRepository;

@Service
public class DoctorService {

    private final DoctorRepository doctors;

    public DoctorService(DoctorRepository doctors) {
        this.doctors = doctors;
    }

    public DoctorResponse create(CreateDoctorRequest request) {
        Doctor saved = doctors.save(new Doctor(request.name(), request.specialty(), request.username()));
        return DoctorResponse.from(saved);
    }

    public List<DoctorResponse> findAll() {
        return doctors.findAll().stream().map(DoctorResponse::from).toList();
    }

    public DoctorResponse findById(Long id) {
        return DoctorResponse.from(getDoctor(id));
    }

    Doctor getDoctor(Long id) {
        return doctors.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor " + id + " not found"));
    }
}
