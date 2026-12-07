package tn.tp.dev.doctor_service.dto;

import tn.tp.dev.doctor_service.model.Doctor;

public record DoctorResponse(Long id, String name, String specialty, String username) {

    public static DoctorResponse from(Doctor doctor) {
        return new DoctorResponse(doctor.getId(), doctor.getName(), doctor.getSpecialty(), doctor.getUsername());
    }
}
